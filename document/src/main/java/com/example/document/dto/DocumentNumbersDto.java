package com.example.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record DocumentNumbersDto(
        @Size(min = 1, max = 1000)
        Set<@NotBlank String> numbers
) {
}
