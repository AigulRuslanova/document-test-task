package com.example.document.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record DocumentTestingRequest(
        @Min(1) @Max(16) int threadsCount,
        @Min(1) int attemptsCount
) {
}
