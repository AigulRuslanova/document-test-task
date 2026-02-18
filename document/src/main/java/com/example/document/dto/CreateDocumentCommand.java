package com.example.document.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateDocumentCommand(
        @NotBlank String author,
        @NotBlank String name
) {
}
