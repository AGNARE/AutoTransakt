package com.autotransact.repository;

import com.autotransact.domain.BankAccount;
import com.autotransact.domain.CurrencyCode;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, UUID> {
    Optional<BankAccount> findByCurrencyAndAccountTypeAndActiveTrue(CurrencyCode currency, String accountType);
    Optional<BankAccount> findByAccountNumber(String accountNumber);
}
