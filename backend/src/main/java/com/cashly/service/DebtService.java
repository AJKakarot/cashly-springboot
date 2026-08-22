package com.cashly.service;

import com.cashly.dto.request.CreateDebtRequest;
import com.cashly.dto.request.UpdateDebtRequest;
import com.cashly.dto.response.DebtResponse;
import com.cashly.entity.Debt;
import com.cashly.entity.DebtStatus;
import com.cashly.entity.DebtType;
import com.cashly.exception.BadRequestException;
import com.cashly.exception.ResourceNotFoundException;
import com.cashly.repository.DebtRepository;
import com.cashly.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DebtService {

    private final DebtRepository repository;
    private final EntityMapper mapper;

    public DebtService(DebtRepository repository, EntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<DebtResponse> findAll() {
        UUID userId = SecurityUtils.currentUserId();
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(mapper::toDebtResponse)
                .toList();
    }

    @Transactional
    public DebtResponse create(CreateDebtRequest request) {
        if (request.getPerson() == null || request.getPerson().isBlank()) {
            throw new BadRequestException("Person is required");
        }
        if (request.getAmount() == null) {
            throw new BadRequestException("Amount is required");
        }
        if (request.getType() == null || request.getType().isBlank()) {
            throw new BadRequestException("Type is required");
        }
        UUID userId = SecurityUtils.currentUserId();
        Debt debt = Debt.builder()
                .userId(userId)
                .person(request.getPerson())
                .amount(request.getAmount())
                .type(parseType(request.getType()))
                .dueDate(DateParser.parseOptionalDate(request.getDueDate()))
                .status(parseStatus(request.getStatus()))
                .notes(request.getNotes() != null ? request.getNotes() : "")
                .build();
        return mapper.toDebtResponse(repository.save(debt));
    }

    @Transactional
    public DebtResponse update(UUID id, UpdateDebtRequest request) {
        UUID userId = SecurityUtils.currentUserId();
        Debt debt = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Debt not found"));

        if (request.getPerson() != null) debt.setPerson(request.getPerson());
        if (request.getAmount() != null) debt.setAmount(request.getAmount());
        if (request.getType() != null) debt.setType(parseType(request.getType()));
        if (request.getDueDate() != null) debt.setDueDate(DateParser.parseOptionalDate(request.getDueDate()));
        if (request.getStatus() != null) debt.setStatus(parseStatus(request.getStatus()));
        if (request.getNotes() != null) debt.setNotes(request.getNotes());

        return mapper.toDebtResponse(repository.save(debt));
    }

    @Transactional
    public void delete(UUID id) {
        UUID userId = SecurityUtils.currentUserId();
        Debt debt = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Debt not found"));
        repository.delete(debt);
    }

    private DebtType parseType(String type) {
        try {
            return DebtType.valueOf(type);
        } catch (Exception ex) {
            throw new BadRequestException("Invalid debt type: " + type);
        }
    }

    private DebtStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return DebtStatus.Pending;
        }
        try {
            return DebtStatus.valueOf(status);
        } catch (Exception ex) {
            throw new BadRequestException("Invalid debt status: " + status);
        }
    }
}
