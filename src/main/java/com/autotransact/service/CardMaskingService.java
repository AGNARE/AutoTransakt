package com.autotransact.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class CardMaskingService {

    public String mask(String rawCardNumber) {
        String digits = rawCardNumber.replaceAll("\\D", "");
        if (digits.length() <= 10) {
            return StringUtils.rightPad(StringUtils.left(digits, 2), digits.length(), '*');
        }
        return digits.substring(0, 6) + "*".repeat(digits.length() - 10) + digits.substring(digits.length() - 4);
    }
}
