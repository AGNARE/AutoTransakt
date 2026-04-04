package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.PostingStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PostingDto(
        UUID id,
        String deviceCode,
        CurrencyCode currency,
        BigDecimal totalAmount,
        BigDecimal totalAmountKgs,
        Integer txCount,
        PostingStatus status,
        String externalReference,
        OffsetDateTime createdAt
) {
}
