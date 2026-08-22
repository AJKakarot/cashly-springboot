package com.cashly.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateDebtRequest {
    private String person;
    private BigDecimal amount;
    private String type;
    private String dueDate;
    private String status;
    private String notes;
}
