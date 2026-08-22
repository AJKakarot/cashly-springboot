package com.cashly.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParseAudioRequest {

    @NotBlank
    private String audio;

    private String mimeType = "audio/webm";

    /** Optional — server uses GROQ_API_KEY env when omitted */
    private String apiKey;
}
