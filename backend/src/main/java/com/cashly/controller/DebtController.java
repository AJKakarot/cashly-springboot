package com.cashly.controller;

import com.cashly.dto.request.CreateDebtRequest;
import com.cashly.dto.request.UpdateDebtRequest;
import com.cashly.dto.response.DebtResponse;
import com.cashly.dto.response.SuccessResponse;
import com.cashly.service.DebtService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/debts")
public class DebtController {

    private final DebtService debtService;

    public DebtController(DebtService debtService) {
        this.debtService = debtService;
    }

    @GetMapping
    public List<DebtResponse> list() {
        return debtService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DebtResponse create(@RequestBody CreateDebtRequest request) {
        return debtService.create(request);
    }

    @PutMapping("/{id}")
    public DebtResponse update(@PathVariable UUID id, @RequestBody UpdateDebtRequest request) {
        return debtService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public SuccessResponse delete(@PathVariable UUID id) {
        debtService.delete(id);
        return SuccessResponse.builder().success(true).build();
    }
}
