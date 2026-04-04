package com.autotransact.service;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.CurrencyRate;
import com.autotransact.exception.AppException;
import com.autotransact.repository.CurrencyRateRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CurrencyRateService {

    private final CurrencyRateRepository currencyRateRepository;

    public CurrencyRateService(CurrencyRateRepository currencyRateRepository) {
        this.currencyRateRepository = currencyRateRepository;
    }

    @Cacheable("currencyRates")
    public BigDecimal findRateToKgs(CurrencyCode currencyCode, LocalDate operationDate) {
        if (currencyCode == CurrencyCode.KGS) {
            return BigDecimal.ONE;
        }

        return currencyRateRepository.findByCurrCodeAndRateDate(currencyCode, operationDate)
                .map(CurrencyRate::getRateToKgs)
                .orElseGet(() -> {
                    List<CurrencyRate> lagRates = currencyRateRepository
                            .findByCurrCodeAndRateDateLessThanEqualOrderByRateDateDesc(currencyCode, operationDate);
                    if (lagRates.isEmpty()) {
                        throw new AppException(HttpStatus.UNPROCESSABLE_ENTITY,
                                "CURRENCY_RATE_UNAVAILABLE",
                                "Currency rate is unavailable for " + currencyCode);
                    }
                    return lagRates.get(0).getRateToKgs();
                });
    }
}
