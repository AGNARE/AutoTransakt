package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.ReportType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class ReportDtos {

    private ReportDtos() {
    }

    public record ReportSummaryResponse(
            ReportType reportType,
            LocalDate dateFrom,
            LocalDate dateTo,
            OffsetDateTime generatedAt,
            String generatedBy,
            BigDecimal grandTotalKgs,
            List<CurrencySummary> currencies,
            List<DeviceSummary> devices,
            List<PostingLine> postings
    ) {
    }

    public record CurrencySummary(
            CurrencyCode currency,
            long transactionCount,
            BigDecimal totalAmount,
            BigDecimal rateToKgs,
            BigDecimal totalAmountKgs
    ) {
    }

    public record DeviceSummary(
            String deviceCode,
            CurrencyCode currency,
            BigDecimal totalAmount,
            BigDecimal totalAmountKgs
    ) {
    }

    public record PostingLine(
            String deviceCode,
            CurrencyCode currency,
            BigDecimal totalAmount,
            String status,
            String externalReference
    ) {
    }
}
