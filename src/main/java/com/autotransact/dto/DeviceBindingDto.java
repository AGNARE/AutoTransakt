package com.autotransact.dto;

import com.autotransact.domain.CurrencyCode;
import java.time.LocalDate;

public record DeviceBindingDto(
    String deviceCode, 
    String bankAccountNumber, 
    CurrencyCode currency, 
    LocalDate validFrom, 
    LocalDate validTo
) {}
