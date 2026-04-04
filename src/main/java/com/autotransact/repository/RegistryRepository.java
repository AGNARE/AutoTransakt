package com.autotransact.repository;

import com.autotransact.domain.Registry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistryRepository extends JpaRepository<Registry, UUID> {
    Optional<Registry> findByMpcRegistryId(String mpcRegistryId);
    List<Registry> findTop20ByOrderByReceivedAtDesc();
}
