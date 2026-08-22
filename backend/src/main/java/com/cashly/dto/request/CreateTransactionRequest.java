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
public class CreateTransactionRequest {

    /** ISO-8601 string from Next.js frontend, e.g. 2026-07-16T00:00:00.000Z */
    @NotNull
    private String date;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal amount;

    private String currency = "INR";

    @NotBlank
    private String type;

    @NotBlank
    private String category;

    private String description = "";
    private String notes = "";
    private String tags = "";

    @JsonProperty("receiptUrl")
    private String receiptUrl = "";
}
