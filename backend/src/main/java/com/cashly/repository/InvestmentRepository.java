package com.cashly.repository;

import com.cashly.entity.Investment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvestmentRepository extends JpaRepository<Investment, UUID> {
    List<Investment> findByUserIdOrderByDateAddedDesc(UUID userId);
    Optional<Investment> findByIdAndUserId(UUID id, UUID userId);
}
