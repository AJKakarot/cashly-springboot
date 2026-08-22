package com.cashly.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class InvestmentResponse {

    @JsonProperty("_id")
    private String id;
    private String name;
    private String type;
    private BigDecimal investedAmount;
    private BigDecimal currentValue;
    private String dateAdded;
}
