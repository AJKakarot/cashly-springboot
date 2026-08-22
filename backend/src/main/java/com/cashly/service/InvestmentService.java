package com.cashly.service;

import com.cashly.dto.request.CreateInvestmentRequest;
import com.cashly.dto.request.UpdateInvestmentRequest;
import com.cashly.dto.response.InvestmentResponse;
import com.cashly.entity.Investment;
import com.cashly.exception.ResourceNotFoundException;
import com.cashly.repository.InvestmentRepository;
import com.cashly.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class InvestmentService {

    private final InvestmentRepository repository;
    private final EntityMapper mapper;

    public InvestmentService(InvestmentRepository repository, EntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<InvestmentResponse> findAll() {
        UUID userId = SecurityUtils.currentUserId();
        return repository.findByUserIdOrderByDateAddedDesc(userId).stream()
                .map(mapper::toInvestmentResponse)
                .toList();
    }

    @Transactional
    public InvestmentResponse create(CreateInvestmentRequest request) {
        UUID userId = SecurityUtils.currentUserId();
        Investment investment = Investment.builder()
                .userId(userId)
                .name(request.getName())
                .type(request.getType())
                .investedAmount(request.getInvestedAmount())
                .currentValue(request.getCurrentValue())
                .dateAdded(DateParser.parseDate(request.getDateAdded()))
                .build();
        return mapper.toInvestmentResponse(repository.save(investment));
    }

    @Transactional
    public InvestmentResponse update(UUID id, UpdateInvestmentRequest request) {
        UUID userId = SecurityUtils.currentUserId();
        Investment investment = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Investment not found"));

        if (request.getName() != null) investment.setName(request.getName());
        if (request.getType() != null) investment.setType(request.getType());
        if (request.getInvestedAmount() != null) investment.setInvestedAmount(request.getInvestedAmount());
        if (request.getCurrentValue() != null) investment.setCurrentValue(request.getCurrentValue());
        if (request.getDateAdded() != null) investment.setDateAdded(DateParser.parseDate(request.getDateAdded()));

        return mapper.toInvestmentResponse(repository.save(investment));
    }

    @Transactional
    public void delete(UUID id) {
        UUID userId = SecurityUtils.currentUserId();
        Investment investment = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Investment not found"));
        repository.delete(investment);
    }
}
