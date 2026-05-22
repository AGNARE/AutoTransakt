package com.autotransact.repository;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.DeviceBankAccount;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeviceBankAccountRepository extends JpaRepository<DeviceBankAccount, UUID> {

    @Query("""
        select dba from DeviceBankAccount dba
        where dba.device.deviceCode = :deviceCode
          and dba.currency = :currency
          and :date >= dba.validFrom
          and (dba.validTo is null or :date <= dba.validTo)
        """)
    Optional<DeviceBankAccount> findActiveMapping(
            @Param("deviceCode") String deviceCode,
            @Param("currency") CurrencyCode currency,
            @Param("date") LocalDate date
    );
}
