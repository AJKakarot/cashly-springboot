package com.cashly.controller;

import com.cashly.dto.request.InsightsRequest;
import com.cashly.dto.request.ParseAudioRequest;
import com.cashly.dto.request.ParseTextRequest;
import com.cashly.dto.response.InsightResponse;
import com.cashly.dto.response.ParsedItemResponse;
import com.cashly.service.AiService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/parse-text")
    public List<ParsedItemResponse> parseText(@Valid @RequestBody ParseTextRequest request) {
        return aiService.parseText(request.getText(), request.getApiKey());
    }

    @PostMapping("/parse-audio")
    public List<ParsedItemResponse> parseAudio(@Valid @RequestBody ParseAudioRequest request) {
        return aiService.parseAudio(request.getAudio(), request.getMimeType(), request.getApiKey());
    }

    @PostMapping("/insights")
    public List<InsightResponse> insights(@Valid @RequestBody InsightsRequest request) {
        return aiService.generateInsights(request.getSummary(), request.getApiKey());
    }
}
