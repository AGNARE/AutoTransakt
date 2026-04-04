package com.autotransact.dto;

import com.autotransact.domain.RegistryStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

public record DashboardOverviewDto(
        long todayTransactions,
        long failedTransactions,
        Map<String, BigDecimal> sumsByCurrency,
        LastRegistry lastRegistry
) {
    public record LastRegistry(
            String mpcRegistryId,
            RegistryStatus status,
            OffsetDateTime receivedAt
    ) {
    }
}
