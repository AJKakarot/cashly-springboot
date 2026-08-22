package com.cashly.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cashly.jwt")
public record JwtProperties(String secret, long expirationMs) {
}
