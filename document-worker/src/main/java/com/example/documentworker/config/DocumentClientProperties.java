package com.example.documentworker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.document.client")
public record DocumentClientProperties(
        String url
) {
}
