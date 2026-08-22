package com.cashly.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateInvestmentRequest {
    private String name;
    private String type;

    @JsonProperty("investedAmount")
    private BigDecimal investedAmount;

    @JsonProperty("currentValue")
    private BigDecimal currentValue;

    @JsonProperty("dateAdded")
    private String dateAdded;
}
