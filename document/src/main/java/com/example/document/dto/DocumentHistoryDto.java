package com.example.document.dto;

import com.example.document.domain.DocumentAction;

import java.time.ZonedDateTime;

public record DocumentHistoryDto(
        String initiator,
        ZonedDateTime actionTime,
        DocumentAction action,
        String comment
) {
}
