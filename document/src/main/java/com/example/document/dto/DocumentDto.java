package com.example.document.dto;

import com.example.document.domain.DocumentStatus;

import java.time.ZonedDateTime;
import java.util.List;

public record DocumentDto(
        String number,
        String author,
        String name,
        DocumentStatus status,
        ZonedDateTime createdAt,
        ZonedDateTime updatedAt,
        List<DocumentHistoryDto> history
) {
}
