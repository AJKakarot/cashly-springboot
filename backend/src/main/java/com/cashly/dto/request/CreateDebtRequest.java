package com.cashly.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateDebtRequest {

    private String person;
    private BigDecimal amount;
    private String type;

    /** Empty string or ISO/date string from frontend */
    private String dueDate = "";
    private String status = "Pending";
    private String notes = "";
}
