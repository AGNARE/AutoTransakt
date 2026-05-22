package com.autotransact.service;

import com.autotransact.dto.RegistryDtos.RegistryImportRequest;
import com.autotransact.dto.RegistryDtos.RegistryTransactionItem;
import com.autotransact.domain.CurrencyCode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MpcRegistryClient {

    public RegistryImportRequest fetchRegistry(LocalDate registryDate) {
        return fetchRegistry(registryDate, 0, 1500);
    }

    public RegistryImportRequest fetchRegistry(LocalDate registryDate, int page, int size) {
        String registryId = "MPC-" + registryDate + "-" + UUID.randomUUID().toString().substring(0, 8);
        List<RegistryTransactionItem> allTransactions = new ArrayList<>();
        
        // Генерируем 1500 записей для имитации большого реестра
        for (int i = 1; i <= 1500; i++) {
            String deviceCode = (i % 2 == 0) ? "POS-001" : "POS-002";
            CurrencyCode curr = CurrencyCode.values()[i % CurrencyCode.values().length];
            BigDecimal amount = new BigDecimal(100 + (i * 7) % 5000).setScale(2);
            allTransactions.add(new RegistryTransactionItem(
                    "TX-" + i,
                    deviceCode,
                    registryDate.atTime(10, 0).plusMinutes(i).atOffset(ZoneOffset.ofHours(6)),
                    curr,
                    amount,
                    "440563" + String.format("%010d", i)
            ));
        }

        int fromIndex = Math.min(page * size, allTransactions.size());
        int toIndex = Math.min(fromIndex + size, allTransactions.size());
        List<RegistryTransactionItem> pagedTransactions = allTransactions.subList(fromIndex, toIndex);

        return new RegistryImportRequest(registryId, registryDate, pagedTransactions);
    }
}
