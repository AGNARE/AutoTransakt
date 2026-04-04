package com.autotransact.service;

import com.autotransact.domain.ReportType;
import com.autotransact.domain.Transaction;
import com.autotransact.domain.TransactionStatus;
import com.autotransact.dto.ReportDtos.CurrencySummary;
import com.autotransact.dto.ReportDtos.DeviceSummary;
import com.autotransact.dto.ReportDtos.PostingLine;
import com.autotransact.dto.ReportDtos.ReportSummaryResponse;
import com.autotransact.exception.AppException;
import com.autotransact.repository.PostingRepository;
import com.autotransact.repository.TransactionRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final PostingRepository postingRepository;
    private final CurrencyRateService currencyRateService;

    public ReportService(TransactionRepository transactionRepository,
                         PostingRepository postingRepository,
                         CurrencyRateService currencyRateService) {
        this.transactionRepository = transactionRepository;
        this.postingRepository = postingRepository;
        this.currencyRateService = currencyRateService;
    }

    public ReportSummaryResponse buildReport(ReportType type, LocalDate date, LocalDate from, LocalDate to) {
        LocalDate dateFrom = resolveFrom(type, date, from, to);
        LocalDate dateTo = resolveTo(type, date, from, to);

        OffsetDateTime fromDateTime = dateFrom.atStartOfDay().atOffset(ZoneOffset.ofHours(6));
        OffsetDateTime toDateTime = dateTo.plusDays(1).atStartOfDay().minusNanos(1).atOffset(ZoneOffset.ofHours(6));

        List<Transaction> transactions = transactionRepository.search(
                null, TransactionStatus.COMPLETED, null, fromDateTime, toDateTime);

        var byCurrency = transactions.stream().collect(Collectors.groupingBy(Transaction::getCurr));
        List<CurrencySummary> currencySummaries = byCurrency.entrySet().stream()
                .map(entry -> new CurrencySummary(
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream().map(Transaction::getAmnt).reduce(BigDecimal.ZERO, BigDecimal::add),
                        currencyRateService.findRateToKgs(entry.getKey(), dateTo),
                        entry.getValue().stream().map(Transaction::getAmntKgs).filter(Objects::nonNull)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                ))
                .sorted(Comparator.comparing(summary -> summary.currency().name()))
                .toList();

        List<DeviceSummary> deviceSummaries = transactions.stream()
                .collect(Collectors.groupingBy(tx -> tx.getDeviceCode() + "|" + tx.getCurr()))
                .entrySet().stream()
                .map(entry -> {
                    List<Transaction> group = entry.getValue();
                    return new DeviceSummary(
                            group.get(0).getDeviceCode(),
                            group.get(0).getCurr(),
                            group.stream().map(Transaction::getAmnt).reduce(BigDecimal.ZERO, BigDecimal::add),
                            group.stream().map(Transaction::getAmntKgs).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add)
                    );
                })
                .sorted(Comparator.comparing(DeviceSummary::deviceCode).thenComparing(item -> item.currency().name()))
                .toList();

        List<PostingLine> postingLines = postingRepository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(posting -> new PostingLine(
                        posting.getDeviceCode(),
                        posting.getCurrency(),
                        posting.getTotalAmount(),
                        posting.getStatus().name(),
                        posting.getExternalReference()
                ))
                .toList();

        BigDecimal grandTotal = currencySummaries.stream()
                .map(CurrencySummary::totalAmountKgs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String user = SecurityContextHolder.getContext().getAuthentication() == null
                ? "system"
                : SecurityContextHolder.getContext().getAuthentication().getName();

        return new ReportSummaryResponse(type, dateFrom, dateTo, OffsetDateTime.now(), user, grandTotal,
                currencySummaries, deviceSummaries, postingLines);
    }

    public byte[] exportCsv(ReportSummaryResponse report) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(outputStream), CSVFormat.DEFAULT);
            printer.printRecord("Report Type", report.reportType());
            printer.printRecord("Date From", report.dateFrom());
            printer.printRecord("Date To", report.dateTo());
            printer.printRecord("Generated By", report.generatedBy());
            printer.printRecord();
            printer.printRecord("Currency", "Transactions", "Total Amount", "Rate to KGS", "Total KGS");
            for (CurrencySummary currency : report.currencies()) {
                printer.printRecord(currency.currency(), currency.transactionCount(), currency.totalAmount(),
                        currency.rateToKgs(), currency.totalAmountKgs());
            }
            printer.flush();
            return outputStream.toByteArray();
        } catch (Exception ex) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Не удалось сформировать CSV");
        }
    }

    public byte[] exportPdf(ReportSummaryResponse report) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();
            document.add(new Paragraph("AutoTransact Report"));
            document.add(new Paragraph("Period: " + report.dateFrom() + " - " + report.dateTo()));
            document.add(new Paragraph("Generated by: " + report.generatedBy()));
            document.add(new Paragraph("Grand total KGS: " + report.grandTotalKgs()));
            for (CurrencySummary currency : report.currencies()) {
                document.add(new Paragraph(currency.currency() + ": " + currency.totalAmount() + " / KGS " + currency.totalAmountKgs()));
            }
            document.close();
            return outputStream.toByteArray();
        } catch (Exception ex) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Не удалось сформировать PDF");
        }
    }

    private LocalDate resolveFrom(ReportType type, LocalDate date, LocalDate from, LocalDate to) {
        return switch (type) {
            case DAY -> require(date);
            case WEEK -> require(date).minusDays(require(date).getDayOfWeek().getValue() - 1L);
            case MONTH -> require(date).withDayOfMonth(1);
            case RANGE -> require(from);
        };
    }

    private LocalDate resolveTo(ReportType type, LocalDate date, LocalDate from, LocalDate to) {
        return switch (type) {
            case DAY -> require(date);
            case WEEK -> resolveFrom(type, date, from, to).plusDays(6);
            case MONTH -> require(date).withDayOfMonth(require(date).lengthOfMonth());
            case RANGE -> require(to);
        };
    }

    private LocalDate require(LocalDate value) {
        if (value == null) {
            throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Дата обязательна");
        }
        return value;
    }
}
