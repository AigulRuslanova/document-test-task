package com.example.document.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.document")
public record DocumentProperties(
        String documentNumberPrefix
) {
}
