package com.cashly.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParseTextRequest {

    @NotBlank
    private String text;

    /** Optional — server uses GROQ_API_KEY env when omitted */
    private String apiKey;
}
