package com.autotransact.service;

import com.autotransact.domain.AuditResult;
import com.autotransact.domain.BankAccount;
import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.Posting;
import com.autotransact.domain.PostingStatus;
import com.autotransact.domain.Registry;
import com.autotransact.domain.RegistryStatus;
import com.autotransact.domain.Transaction;
import com.autotransact.domain.TransactionStatus;
import com.autotransact.dto.PostingDto;
import com.autotransact.dto.RegistryDtos.RegistryImportRequest;
import com.autotransact.dto.RegistryDtos.RegistryResponse;
import com.autotransact.dto.RegistryDtos.RegistryTransactionItem;
import com.autotransact.dto.RegistryDtos.TransactionResponse;
import com.autotransact.exception.AppException;
import com.autotransact.repository.BankAccountRepository;
import com.autotransact.repository.DeviceBankAccountRepository;
import com.autotransact.repository.PostingRepository;
import com.autotransact.repository.RegistryRepository;
import com.autotransact.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistryService {

    private final RegistryRepository registryRepository;
    private final TransactionRepository transactionRepository;
    private final PostingRepository postingRepository;
    private final DeviceBankAccountRepository deviceBankAccountRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CardMaskingService cardMaskingService;
    private final CurrencyRateService currencyRateService;
    private final BankPostingClient bankPostingClient;
    private final AuditService auditService;

    public RegistryService(RegistryRepository registryRepository,
                           TransactionRepository transactionRepository,
                           PostingRepository postingRepository,
                           DeviceBankAccountRepository deviceBankAccountRepository,
                           BankAccountRepository bankAccountRepository,
                           CardMaskingService cardMaskingService,
                           CurrencyRateService currencyRateService,
                           BankPostingClient bankPostingClient,
                           AuditService auditService) {
        this.registryRepository = registryRepository;
        this.transactionRepository = transactionRepository;
        this.postingRepository = postingRepository;
        this.deviceBankAccountRepository = deviceBankAccountRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.cardMaskingService = cardMaskingService;
        this.currencyRateService = currencyRateService;
        this.bankPostingClient = bankPostingClient;
        this.auditService = auditService;
    }

    @Transactional
    public RegistryResponse importRegistry(RegistryImportRequest request) {
        registryRepository.findByMpcRegistryId(request.mpcRegistryId()).ifPresent(existing -> {
            throw new AppException(HttpStatus.CONFLICT, "DUPLICATE_REGISTRY", "Registry already processed");
        });

        Registry registry = new Registry();
        registry.setId(UUID.randomUUID());
        registry.setMpcRegistryId(request.mpcRegistryId());
        registry.setRegistryDate(request.registryDate());
        registry.setReceivedAt(OffsetDateTime.now());
        registry.setTotalRecords(request.transactions().size());
        registry.setStatus(RegistryStatus.PROCESSING);
        registryRepository.save(registry);

        List<Transaction> storedTransactions = new ArrayList<>();
        for (RegistryTransactionItem item : request.transactions()) {
            Transaction transaction = new Transaction();
            transaction.setId(UUID.randomUUID());
            transaction.setRegistry(registry);
            transaction.setDeviceCode(item.deviceCode());
            transaction.setOperDateTime(item.operDateTime());
            transaction.setCurr(item.curr());
            transaction.setAmnt(item.amnt().setScale(2, RoundingMode.HALF_UP));
            transaction.setCardNumberMasked(cardMaskingService.mask(item.cardNumber()));
            transaction.setExternalTransactionId(item.externalTransactionId());
            transaction.setStatus(TransactionStatus.PENDING);
            transaction.setCreatedAt(OffsetDateTime.now());
            storedTransactions.add(transaction);
        }
        transactionRepository.saveAll(storedTransactions);
        auditService.log("REGISTRY_RECEIVED", "Registry", registry.getId().toString(),
                "Registry received " + registry.getMpcRegistryId(), AuditResult.SUCCESS);

        processPendingTransactions(registry);
        return toRegistryResponse(registryRepository.save(registry));
    }

    @Transactional
    protected void processPendingTransactions(Registry registry) {
        List<TransactionRepository.AggregatedPostingView> groups =
                transactionRepository.aggregatePendingByRegistry(registry.getId(), TransactionStatus.PENDING);
        List<Transaction> allTransactions = transactionRepository.findByRegistryId(registry.getId());
        for (TransactionRepository.AggregatedPostingView group : groups) {
            List<Transaction> related = allTransactions.stream()
                    .filter(tx -> tx.getStatus() == TransactionStatus.PENDING)
                    .filter(tx -> tx.getDeviceCode().equals(group.getDeviceCode()) && tx.getCurr() == group.getCurrency())
                    .toList();

            var mapping = deviceBankAccountRepository.findActiveMapping(
                    group.getDeviceCode(),
                    group.getCurrency().name(),
                    registry.getRegistryDate()
            );

            if (mapping.isEmpty()) {
                markFailed(related, "ACCOUNT_NOT_FOUND", "Account for device is not mapped");
                continue;
            }

            BigDecimal totalAmountKgs = BigDecimal.ZERO;
            boolean hasRateError = false;
            for (Transaction transaction : related) {
                try {
                    BigDecimal rate = currencyRateService.findRateToKgs(
                            transaction.getCurr(),
                            transaction.getOperDateTime().toLocalDate()
                    );
                    transaction.setAmntKgs(transaction.getAmnt().multiply(rate).setScale(2, RoundingMode.HALF_UP));
                    totalAmountKgs = totalAmountKgs.add(transaction.getAmntKgs());
                } catch (AppException ex) {
                    hasRateError = true;
                    transaction.setStatus(TransactionStatus.FAILED);
                    transaction.setErrorCode(ex.getCode());
                    transaction.setErrorDetails(ex.getMessage());
                }
            }
            transactionRepository.saveAll(related);

            if (hasRateError) {
                auditService.log("ERROR", "Registry", registry.getId().toString(),
                        "Failed to calculate currency rate for part of registry", AuditResult.WARNING);
                continue;
            }

            BankAccount debitAccount = bankAccountRepository
                    .findByCurrencyAndAccountTypeAndActiveTrue(group.getCurrency(), "TRANSIT")
                    .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Transit account not found"));

            Posting posting = new Posting();
            posting.setId(UUID.randomUUID());
            posting.setRegistry(registry);
            posting.setDeviceCode(group.getDeviceCode());
            posting.setCurrency(group.getCurrency());
            posting.setDebitAccount(debitAccount);
            posting.setCreditAccount(mapping.get().getBankAccount());
            posting.setTotalAmount(group.getTotalAmount().setScale(2, RoundingMode.HALF_UP));
            posting.setTotalAmountKgs(totalAmountKgs.setScale(2, RoundingMode.HALF_UP));
            posting.setTxCount((int) group.getTxCount());
            posting.setStatus(PostingStatus.SENT);
            posting.setExternalReference(bankPostingClient.createPosting(posting));
            posting.setCreatedAt(OffsetDateTime.now());
            posting.setProcessedAt(OffsetDateTime.now());
            postingRepository.save(posting);

            for (Transaction transaction : related) {
                transaction.setStatus(TransactionStatus.COMPLETED);
            }
            transactionRepository.saveAll(related);
            auditService.log("POSTING_CREATED", "Posting", posting.getId().toString(),
                    "Posting created for " + group.getDeviceCode() + " / " + group.getCurrency().name(), AuditResult.SUCCESS);
        }

        registry.setProcessedAt(OffsetDateTime.now());
        registry.setStatus(RegistryStatus.DONE);
    }

    private void markFailed(List<Transaction> transactions, String errorCode, String details) {
        for (Transaction transaction : transactions) {
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setErrorCode(errorCode);
            transaction.setErrorDetails(details);
        }
        transactionRepository.saveAll(transactions);
        auditService.log("ERROR", "Transaction", null, details, AuditResult.WARNING);
    }

    public RegistryResponse fetchAndImport(LocalDate date, MpcRegistryClient client) {
        return importRegistry(client.fetchRegistry(date));
    }

    public List<RegistryResponse> getRecentRegistries() {
        return registryRepository.findTop20ByOrderByReceivedAtDesc().stream()
                .map(this::toRegistryResponse)
                .toList();
    }

    public List<TransactionResponse> searchTransactions(String deviceCode,
                                                        String status,
                                                        String currency,
                                                        OffsetDateTime from,
                                                        OffsetDateTime to) {
        return transactionRepository.search(deviceCode,
                        status == null ? null : TransactionStatus.valueOf(status),
                        currency == null ? null : CurrencyCode.valueOf(currency),
                        from,
                        to)
                .stream()
                .map(tx -> new TransactionResponse(
                        tx.getId(),
                        tx.getDeviceCode(),
                        tx.getOperDateTime(),
                        tx.getCurr(),
                        tx.getAmnt(),
                        tx.getAmntKgs(),
                        tx.getCardNumberMasked(),
                        tx.getStatus(),
                        tx.getErrorCode()))
                .toList();
    }

    public List<PostingDto> getRecentPostings() {
        return postingRepository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(posting -> new PostingDto(
                        posting.getId(),
                        posting.getDeviceCode(),
                        posting.getCurrency(),
                        posting.getTotalAmount(),
                        posting.getTotalAmountKgs(),
                        posting.getTxCount(),
                        posting.getStatus(),
                        posting.getExternalReference(),
                        posting.getCreatedAt()))
                .toList();
    }

    private RegistryResponse toRegistryResponse(Registry registry) {
        return new RegistryResponse(
                registry.getId(),
                registry.getMpcRegistryId(),
                registry.getRegistryDate(),
                registry.getStatus(),
                registry.getTotalRecords(),
                registry.getReceivedAt(),
                registry.getProcessedAt(),
                registry.getErrorDetails()
        );
    }
}
