package com.cashly.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cashly.google")
public record GoogleProperties(String clientId) {
}
