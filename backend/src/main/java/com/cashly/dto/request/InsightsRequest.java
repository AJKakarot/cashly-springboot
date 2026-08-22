package com.cashly.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InsightsRequest {

    @NotBlank
    private String summary;

    /** Optional — server uses GROQ_API_KEY env when omitted */
    private String apiKey;
}
