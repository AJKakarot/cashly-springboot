package com.cashly.service;

import com.cashly.dto.request.CreateBudgetRequest;
import com.cashly.dto.request.UpdateBudgetRequest;
import com.cashly.dto.response.BudgetResponse;
import com.cashly.entity.Budget;
import com.cashly.exception.ResourceNotFoundException;
import com.cashly.repository.BudgetRepository;
import com.cashly.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BudgetService {

    private final BudgetRepository repository;
    private final EntityMapper mapper;

    public BudgetService(BudgetRepository repository, EntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<BudgetResponse> findAll() {
        UUID userId = SecurityUtils.currentUserId();
        return repository.findByUserId(userId).stream()
                .map(mapper::toBudgetResponse)
                .toList();
    }

    @Transactional
    public BudgetResponse createOrUpsert(CreateBudgetRequest request) {
        UUID userId = SecurityUtils.currentUserId();
        Budget budget = repository.findByUserIdAndCategoryAndMonth(userId, request.getCategory(), request.getMonth())
                .orElseGet(() -> Budget.builder()
                        .userId(userId)
                        .category(request.getCategory())
                        .month(request.getMonth())
                        .build());
        budget.setAmount(request.getAmount());
        return mapper.toBudgetResponse(repository.save(budget));
    }

    @Transactional
    public BudgetResponse update(UUID id, UpdateBudgetRequest request) {
        UUID userId = SecurityUtils.currentUserId();
        Budget budget = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (request.getCategory() != null) budget.setCategory(request.getCategory());
        if (request.getAmount() != null) budget.setAmount(request.getAmount());
        if (request.getMonth() != null) budget.setMonth(request.getMonth());

        return mapper.toBudgetResponse(repository.save(budget));
    }

    @Transactional
    public void delete(UUID id) {
        UUID userId = SecurityUtils.currentUserId();
        Budget budget = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));
        repository.delete(budget);
    }
}
