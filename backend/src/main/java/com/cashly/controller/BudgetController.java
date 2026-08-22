package com.cashly.controller;

import com.cashly.dto.request.CreateBudgetRequest;
import com.cashly.dto.request.UpdateBudgetRequest;
import com.cashly.dto.response.BudgetResponse;
import com.cashly.dto.response.SuccessResponse;
import com.cashly.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public List<BudgetResponse> list() {
        return budgetService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse create(@Valid @RequestBody CreateBudgetRequest request) {
        return budgetService.createOrUpsert(request);
    }

    @PutMapping("/{id}")
    public BudgetResponse update(@PathVariable UUID id, @RequestBody UpdateBudgetRequest request) {
        return budgetService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public SuccessResponse delete(@PathVariable UUID id) {
        budgetService.delete(id);
        return SuccessResponse.builder().success(true).build();
    }
}
