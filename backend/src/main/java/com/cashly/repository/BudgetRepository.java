package com.cashly.repository;

import com.cashly.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {
    List<Budget> findByUserId(UUID userId);
    Optional<Budget> findByUserIdAndCategoryAndMonth(UUID userId, String category, String month);
    Optional<Budget> findByIdAndUserId(UUID id, UUID userId);
}
