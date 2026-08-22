package com.cashly.service;

import com.cashly.dto.request.CreateTransactionRequest;
import com.cashly.dto.request.UpdateTransactionRequest;
import com.cashly.dto.response.TransactionResponse;
import com.cashly.entity.Transaction;
import com.cashly.entity.TransactionType;
import com.cashly.exception.BadRequestException;
import com.cashly.exception.ResourceNotFoundException;
import com.cashly.repository.TransactionRepository;
import com.cashly.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final EntityMapper mapper;

    public TransactionService(TransactionRepository repository, EntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<TransactionResponse> findAll() {
        UUID userId = SecurityUtils.currentUserId();
        return repository.findByUserIdOrderByTransactionDateDesc(userId).stream()
                .map(mapper::toTransactionResponse)
                .toList();
    }

    @Transactional
    public TransactionResponse create(CreateTransactionRequest request) {
        UUID userId = SecurityUtils.currentUserId();
        Transaction transaction = Transaction.builder()
                .userId(userId)
                .transactionDate(DateParser.parseDate(request.getDate()))
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "INR")
                .type(parseType(request.getType()))
                .category(request.getCategory())
                .description(defaultString(request.getDescription()))
                .notes(defaultString(request.getNotes()))
                .tags(defaultString(request.getTags()))
                .receiptUrl(defaultString(request.getReceiptUrl()))
                .build();
        return mapper.toTransactionResponse(repository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(UUID id, UpdateTransactionRequest request) {
        UUID userId = SecurityUtils.currentUserId();
        Transaction transaction = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        if (request.getDate() != null) transaction.setTransactionDate(DateParser.parseDate(request.getDate()));
        if (request.getAmount() != null) transaction.setAmount(request.getAmount());
        if (request.getCurrency() != null) transaction.setCurrency(request.getCurrency());
        if (request.getType() != null) transaction.setType(parseType(request.getType()));
        if (request.getCategory() != null) transaction.setCategory(request.getCategory());
        if (request.getDescription() != null) transaction.setDescription(request.getDescription());
        if (request.getNotes() != null) transaction.setNotes(request.getNotes());
        if (request.getTags() != null) transaction.setTags(request.getTags());
        if (request.getReceiptUrl() != null) transaction.setReceiptUrl(request.getReceiptUrl());

        return mapper.toTransactionResponse(repository.save(transaction));
    }

    @Transactional
    public void delete(UUID id) {
        UUID userId = SecurityUtils.currentUserId();
        Transaction transaction = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        repository.delete(transaction);
    }

    private TransactionType parseType(String type) {
        try {
            return TransactionType.valueOf(type);
        } catch (Exception ex) {
            throw new BadRequestException("Invalid transaction type: " + type);
        }
    }

    private String defaultString(String value) {
        return value != null ? value : "";
    }
}
