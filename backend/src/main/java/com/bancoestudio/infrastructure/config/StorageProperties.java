package com.bancoestudio.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(
        String provider,
        long signedUrlExpirationSeconds,
        Supabase supabase,
        Local local
) {

    public record Supabase(String url, String serviceRoleKey, String bucket) {
    }

    public record Local(String directory) {
    }
}
