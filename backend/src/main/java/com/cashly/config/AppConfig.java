package com.cashly.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
@EnableConfigurationProperties({JwtProperties.class, GroqProperties.class, CloudinaryProperties.class, GoogleProperties.class})
public class AppConfig {
}
