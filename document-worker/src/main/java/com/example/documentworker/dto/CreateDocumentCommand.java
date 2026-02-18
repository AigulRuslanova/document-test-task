package com.example.documentworker.dto;

public record CreateDocumentCommand(
        String author,
        String name
) {
}
