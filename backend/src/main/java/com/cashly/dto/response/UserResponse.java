package com.cashly.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class UserResponse {

    @JsonProperty("_id")
    private String id;
    private String email;
    private String name;
    private String profileImage;
    private BigDecimal monthlyBudget;
    private String defaultCurrency;
}
