package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.RegistryStatus;
import com.autotransact.domain.TransactionStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class RegistryDtos {

    private RegistryDtos() {
    }

    public record RegistryImportRequest(
            @NotBlank String mpcRegistryId,
            @NotNull LocalDate registryDate,
            @NotEmpty List<@Valid RegistryTransactionItem> transactions
    ) {
    }

    public record RegistryTransactionItem(
            String externalTransactionId,
            @NotBlank String deviceCode,
            @NotNull OffsetDateTime operDateTime,
            @NotNull CurrencyCode curr,
            @NotNull @Positive BigDecimal amnt,
            @NotBlank String cardNumber
    ) {
    }

    public record RegistryResponse(
            UUID id,
            String mpcRegistryId,
            LocalDate registryDate,
            RegistryStatus status,
            Integer totalRecords,
            OffsetDateTime receivedAt,
            OffsetDateTime processedAt,
            String errorDetails
    ) {
    }

    public record TransactionResponse(
            UUID id,
            String deviceCode,
            OffsetDateTime operDateTime,
            CurrencyCode currency,
            BigDecimal amount,
            BigDecimal amountKgs,
            String cardNumberMasked,
            TransactionStatus status,
            String errorCode
    ) {
    }
}
