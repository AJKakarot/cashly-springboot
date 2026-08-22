package com.cashly.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cashly.groq")
public record GroqProperties(String apiKey, String chatModel, String whisperModel) {
}
