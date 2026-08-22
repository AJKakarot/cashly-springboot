package com.cashly.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class TransactionResponse {

    @JsonProperty("_id")
    private String id;
    private String date;
    private BigDecimal amount;
    private String currency;
    private String type;
    private String category;
    private String description;
    private String notes;
    private String tags;
    private String receiptUrl;
}
