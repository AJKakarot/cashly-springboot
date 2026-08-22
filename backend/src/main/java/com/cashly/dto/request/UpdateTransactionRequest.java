package com.cashly.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateTransactionRequest {
    private String date;
    private BigDecimal amount;
    private String currency;
    private String type;
    private String category;
    private String description;
    private String notes;
    private String tags;

    @JsonProperty("receiptUrl")
    private String receiptUrl;
}
