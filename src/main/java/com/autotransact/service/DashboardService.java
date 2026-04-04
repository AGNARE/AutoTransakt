package com.autotransact.service;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.Registry;
import com.autotransact.domain.TransactionStatus;
import com.autotransact.dto.DashboardOverviewDto;
import com.autotransact.repository.RegistryRepository;
import com.autotransact.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final RegistryRepository registryRepository;

    public DashboardService(TransactionRepository transactionRepository, RegistryRepository registryRepository) {
        this.transactionRepository = transactionRepository;
        this.registryRepository = registryRepository;
    }

    public DashboardOverviewDto getOverview() {
        OffsetDateTime start = OffsetDateTime.now(ZoneOffset.ofHours(6)).toLocalDate().atStartOfDay().atOffset(ZoneOffset.ofHours(6));
        OffsetDateTime end = start.plusDays(1).minusNanos(1);
        var transactions = transactionRepository.search(null, null, null, start, end);

        Map<String, BigDecimal> sumsByCurrency = Arrays.stream(CurrencyCode.values())
                .collect(Collectors.toMap(Enum::name,
                        currency -> transactions.stream()
                                .filter(tx -> tx.getCurr() == currency)
                                .map(tx -> tx.getAmntKgs() == null ? BigDecimal.ZERO : tx.getAmntKgs())
                                .reduce(BigDecimal.ZERO, BigDecimal::add)));

        Optional<Registry> lastRegistry = registryRepository.findTop20ByOrderByReceivedAtDesc().stream().findFirst();
        return new DashboardOverviewDto(
                transactions.size(),
                transactions.stream().filter(tx -> tx.getStatus() == TransactionStatus.FAILED).count(),
                sumsByCurrency,
                lastRegistry.map(registry -> new DashboardOverviewDto.LastRegistry(
                        registry.getMpcRegistryId(), registry.getStatus(), registry.getReceivedAt())).orElse(null)
        );
    }
}
