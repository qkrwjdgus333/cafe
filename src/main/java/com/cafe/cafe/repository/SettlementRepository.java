package com.cafe.cafe.repository;

import com.cafe.cafe.domain.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {
    Optional<Settlement> findTopByOrderBySettledAtDesc();

    Optional<Settlement> findBySettlementDate(LocalDate settlementDate);

    boolean existsBySettlementDate(LocalDate settlementDate);
}
