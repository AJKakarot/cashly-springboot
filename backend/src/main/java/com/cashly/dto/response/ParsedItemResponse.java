package com.cashly.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ParsedItemResponse {
    private String recordType;
    private java.math.BigDecimal amount;
    private String currency;
    private String type;
    private String category;
    private String description;
    private String person;
    private String date;
}
