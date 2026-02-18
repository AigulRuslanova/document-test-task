package com.example.document.dto;

import jakarta.annotation.Nullable;

import java.time.ZonedDateTime;

public record DocumentSearchDto(
        @Nullable String author,
        @Nullable String status,
        @Nullable DocumentCreationPeriod period
) {

    public record DocumentCreationPeriod(
            ZonedDateTime from,
            ZonedDateTime to
    ) {
    }

}
