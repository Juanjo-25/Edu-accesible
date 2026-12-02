package com.bancoestudio.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(
        String provider,
        double temperature,
        int timeoutSeconds,
        int maxContextChars,
        Proveedor openai,
        Proveedor gemini
) {

    public record Proveedor(String apiKey, String model) {
    }
}
