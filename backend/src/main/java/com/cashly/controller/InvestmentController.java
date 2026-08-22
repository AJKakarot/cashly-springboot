package com.cashly.controller;

import com.cashly.dto.request.CreateInvestmentRequest;
import com.cashly.dto.request.UpdateInvestmentRequest;
import com.cashly.dto.response.InvestmentResponse;
import com.cashly.dto.response.SuccessResponse;
import com.cashly.service.InvestmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/investments")
public class InvestmentController {

    private final InvestmentService investmentService;

    public InvestmentController(InvestmentService investmentService) {
        this.investmentService = investmentService;
    }

    @GetMapping
    public List<InvestmentResponse> list() {
        return investmentService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvestmentResponse create(@Valid @RequestBody CreateInvestmentRequest request) {
        return investmentService.create(request);
    }

    @PutMapping("/{id}")
    public InvestmentResponse update(@PathVariable UUID id, @RequestBody UpdateInvestmentRequest request) {
        return investmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public SuccessResponse delete(@PathVariable UUID id) {
        investmentService.delete(id);
        return SuccessResponse.builder().success(true).build();
    }
}
