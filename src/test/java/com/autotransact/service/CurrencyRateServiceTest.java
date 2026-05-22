package com.autotransact.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.CurrencyRate;
import com.autotransact.repository.CurrencyRateRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CurrencyRateServiceTest {

    @Mock
    private CurrencyRateRepository repository;

    @InjectMocks
    private CurrencyRateService service;

    @Test
    void testFindRateKgs() {
        BigDecimal rate = service.findRateToKgs(CurrencyCode.KGS, LocalDate.now());
        assertThat(rate).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void testFindRateFallback() {
        LocalDate today = LocalDate.now();
        CurrencyCode usd = CurrencyCode.USD;
        BigDecimal expectedRate = new BigDecimal("89.50");

        when(repository.findByCurrCodeAndRateDate(usd, today)).thenReturn(Optional.empty());
        
        CurrencyRate lagRate = new CurrencyRate();
        lagRate.setRateToKgs(expectedRate);
        
        when(repository.findByCurrCodeAndRateDateLessThanEqualOrderByRateDateDesc(usd, today))
                .thenReturn(List.of(lagRate));

        BigDecimal actualRate = service.findRateToKgs(usd, today);
        assertThat(actualRate).isEqualByComparingTo(expectedRate);
    }
}
