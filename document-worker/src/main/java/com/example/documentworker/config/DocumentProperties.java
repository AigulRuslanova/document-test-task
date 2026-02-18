package com.example.documentworker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.document")
public record DocumentProperties(
        int countToCreate,
        int countToSubmit,
        int countToApprove,
        String author,
        String namePrefix
) {
}
