package com.cashly.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cashly.cloudinary")
public record CloudinaryProperties(String cloudName, String apiKey, String apiSecret, String folder) {
}
