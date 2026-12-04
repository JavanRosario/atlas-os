package com.atlasos.atlas_os_backend.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "atlas.security.cors")
public record CorsProperties(
        List<String> allowedOrigins
) {
    public CorsProperties {
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            allowedOrigins = List.of("http://localhost:5173");
        } else {
            allowedOrigins = allowedOrigins.stream()
                    .filter(origin -> origin != null && !origin.isBlank())
                    .map(String::trim)
                    .toList();
            if (allowedOrigins.isEmpty()) {
                allowedOrigins = List.of("http://localhost:5173");
            }
        }
        if (allowedOrigins.contains("*")) {
            throw new IllegalStateException(
                    "Origem curinga '*' não é permitida em 'atlas.security.cors.allowed-origins'. Informe origens explícitas.");
        }
    }
}
