package com.cashly.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateInvestmentRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String type;

    @NotNull
    @DecimalMin("0.0")
    @JsonProperty("investedAmount")
    private BigDecimal investedAmount;

    @NotNull
    @DecimalMin("0.0")
    @JsonProperty("currentValue")
    private BigDecimal currentValue;

    /** ISO-8601 string from frontend */
    @NotNull
    @JsonProperty("dateAdded")
    private String dateAdded;
}
