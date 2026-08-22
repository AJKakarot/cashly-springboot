package com.cashly.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class DebtResponse {

    @JsonProperty("_id")
    private String id;
    private String person;
    private BigDecimal amount;
    private String type;
    private String dueDate;
    private String status;
    private String notes;
}
