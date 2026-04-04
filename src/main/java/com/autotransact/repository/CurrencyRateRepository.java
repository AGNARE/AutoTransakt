package com.autotransact.repository;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.CurrencyRate;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, UUID> {

    Optional<CurrencyRate> findByCurrCodeAndRateDate(CurrencyCode currCode, LocalDate rateDate);

    List<CurrencyRate> findByCurrCodeAndRateDateLessThanEqualOrderByRateDateDesc(CurrencyCode currCode, LocalDate rateDate);
}
