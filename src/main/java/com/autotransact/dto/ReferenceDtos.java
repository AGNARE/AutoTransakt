package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class ReferenceDtos {

    private ReferenceDtos() {
    }

    public record DeviceDto(
            UUID id,
            String deviceCode,
            String merchantName,
            String location,
            String status
    ) {
    }

    public record BankAccountDto(
            UUID id,
            String accountNumber,
            String accountName,
            CurrencyCode currency,
            String accountType,
            boolean active
    ) {
    }

    public record AuditLogDto(
            Long id,
            OffsetDateTime eventTime,
            String eventType,
            String entityType,
            String entityId,
            String description,
            String result
    ) {
    }
}
