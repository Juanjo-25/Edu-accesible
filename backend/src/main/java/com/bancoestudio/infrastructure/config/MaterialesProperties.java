package com.bancoestudio.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.materiales")
public record MaterialesProperties(
        long maxFileSizeBytes,
        int maxTextoCaracteres
) {
}
