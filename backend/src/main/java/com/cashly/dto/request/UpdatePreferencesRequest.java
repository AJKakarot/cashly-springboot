package com.cashly.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdatePreferencesRequest {
    private BigDecimal monthlyBudget;
    private String defaultCurrency;
}
