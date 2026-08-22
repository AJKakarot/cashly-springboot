package com.cashly.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InsightResponse {
    private String emoji;
    private String title;
    private String body;
}
