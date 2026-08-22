package com.cashly.repository;

import com.cashly.entity.Debt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DebtRepository extends JpaRepository<Debt, UUID> {
    List<Debt> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<Debt> findByIdAndUserId(UUID id, UUID userId);
}
