package com.autotransact.repository;

import com.autotransact.domain.CurrencyCode;
import com.autotransact.domain.Transaction;
import com.autotransact.domain.TransactionStatus;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

public interface TransactionRepository extends JpaRepository<Transaction, UUID>, JpaSpecificationExecutor<Transaction> {

    List<Transaction> findByRegistryId(UUID registryId);

    List<Transaction> findTop50ByOrderByOperDateTimeDesc();

    default List<Transaction> search(String deviceCode,
                                     TransactionStatus status,
                                     CurrencyCode currency,
                                     OffsetDateTime from,
                                     OffsetDateTime to) {
        List<Specification<Transaction>> specs = new ArrayList<>();
        if (deviceCode != null && !deviceCode.isBlank()) {
            specs.add((root, query, cb) -> cb.equal(root.get("deviceCode"), deviceCode));
        }
        if (status != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (currency != null) {
            specs.add((root, query, cb) -> cb.equal(root.get("curr"), currency));
        }
        if (from != null) {
            specs.add((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("operDateTime"), from));
        }
        if (to != null) {
            specs.add((root, query, cb) -> cb.lessThanOrEqualTo(root.get("operDateTime"), to));
        }

        Specification<Transaction> specification = specs.stream()
                .reduce(Specification.where(null), Specification::and);

        return findAll(specification, Sort.by(Sort.Direction.DESC, "operDateTime"));
    }

    @Query("""
        select t.deviceCode as deviceCode, t.curr as currency, sum(t.amnt) as totalAmount, count(t.id) as txCount
        from Transaction t
        where t.registry.id = :registryId and t.status = :status
        group by t.deviceCode, t.curr
        """)
    List<AggregatedPostingView> aggregatePendingByRegistry(@Param("registryId") UUID registryId,
                                                           @Param("status") TransactionStatus status);

    interface AggregatedPostingView {
        String getDeviceCode();
        CurrencyCode getCurrency();
        java.math.BigDecimal getTotalAmount();
        long getTxCount();
    }
}
