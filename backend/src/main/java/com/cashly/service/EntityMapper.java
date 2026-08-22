package com.cashly.service;

import com.cashly.dto.response.*;
import com.cashly.entity.*;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Component
public class EntityMapper {

    private static final DateTimeFormatter ISO_INSTANT = DateTimeFormatter.ISO_INSTANT;

    public UserResponse toUserResponse(User user, UserPreference preference) {
        return UserResponse.builder()
                .id(user.getId().toString())
                .email(user.getEmail())
                .name(user.getName())
                .profileImage(user.getProfileImage())
                .monthlyBudget(preference != null ? preference.getMonthlyBudget() : null)
                .defaultCurrency(preference != null ? preference.getDefaultCurrency() : "INR")
                .build();
    }

    public TransactionResponse toTransactionResponse(Transaction t) {
        Instant instant = t.getTransactionDate().atStartOfDay().toInstant(ZoneOffset.UTC);
        return TransactionResponse.builder()
                .id(t.getId().toString())
                .date(ISO_INSTANT.format(instant))
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .type(t.getType().name())
                .category(t.getCategory())
                .description(t.getDescription())
                .notes(t.getNotes())
                .tags(t.getTags())
                .receiptUrl(t.getReceiptUrl())
                .build();
    }

    public DebtResponse toDebtResponse(Debt d) {
        return DebtResponse.builder()
                .id(d.getId().toString())
                .person(d.getPerson())
                .amount(d.getAmount())
                .type(d.getType().name())
                .dueDate(d.getDueDate() != null ? d.getDueDate().toString() : "")
                .status(d.getStatus().name())
                .notes(d.getNotes())
                .build();
    }

    public BudgetResponse toBudgetResponse(Budget b) {
        return BudgetResponse.builder()
                .id(b.getId().toString())
                .category(b.getCategory())
                .amount(b.getAmount())
                .month(b.getMonth())
                .build();
    }

    public InvestmentResponse toInvestmentResponse(Investment i) {
        Instant instant = i.getDateAdded().atStartOfDay().toInstant(ZoneOffset.UTC);
        return InvestmentResponse.builder()
                .id(i.getId().toString())
                .name(i.getName())
                .type(i.getType())
                .investedAmount(i.getInvestedAmount())
                .currentValue(i.getCurrentValue())
                .dateAdded(ISO_INSTANT.format(instant))
                .build();
    }
}
