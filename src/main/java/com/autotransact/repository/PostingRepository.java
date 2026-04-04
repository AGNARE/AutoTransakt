package com.autotransact.repository;

import com.autotransact.domain.Posting;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostingRepository extends JpaRepository<Posting, UUID> {
    List<Posting> findTop50ByOrderByCreatedAtDesc();
}
