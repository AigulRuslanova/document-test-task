package com.example.documentworker.dto;

import java.util.List;

public record DocumentUpdateCommand(
        String initiator,
        String comment,
        List<String> documentNumbers
) {}