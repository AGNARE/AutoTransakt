package com.autotransact.service;

import com.autotransact.dto.RegistryDtos.RegistryImportRequest;
import com.autotransact.dto.RegistryDtos.RegistryTransactionItem;
import com.autotransact.domain.CurrencyCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MpcRegistryClient {

    public RegistryImportRequest fetchRegistry(LocalDate registryDate) {
        return new RegistryImportRequest(
                "MPC-" + registryDate + "-" + UUID.randomUUID().toString().substring(0, 8),
                registryDate,
                List.of(
                        new RegistryTransactionItem("TX-1001", "POS-001",
                                registryDate.atTime(10, 15).atOffset(ZoneOffset.ofHours(6)),
                                CurrencyCode.KGS, new BigDecimal("2500.00"), "4405631234567890"),
                        new RegistryTransactionItem("TX-1002", "POS-001",
                                registryDate.atTime(12, 0).atOffset(ZoneOffset.ofHours(6)),
                                CurrencyCode.USD, new BigDecimal("45.20"), "4405639876543210"),
                        new RegistryTransactionItem("TX-1003", "POS-002",
                                registryDate.atTime(13, 30).atOffset(ZoneOffset.ofHours(6)),
                                CurrencyCode.KZT, new BigDecimal("12000.00"), "5169361234568888"),
                        new RegistryTransactionItem("TX-1004", "POS-002",
                                registryDate.atTime(15, 40).atOffset(ZoneOffset.ofHours(6)),
                                CurrencyCode.EUR, new BigDecimal("85.50"), "5169361234561111")
                )
        );
    }
}
