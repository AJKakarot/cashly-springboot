package com.cashly.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class BudgetResponse {

    @JsonProperty("_id")
    private String id;
    private String category;
    private BigDecimal amount;
    private String month;
}
