package com.cashly.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateBudgetRequest {
    private String category;
    private BigDecimal amount;
    private String month;
}
