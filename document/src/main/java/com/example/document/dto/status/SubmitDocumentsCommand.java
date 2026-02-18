package com.example.document.dto.status;

import com.example.document.domain.DocumentAction;
import com.example.document.domain.DocumentStatus;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record SubmitDocumentsCommand(
        @NotBlank String initiator,
        List<@NotBlank String> documentNumbers,
        String comment
) implements DocumentStatusCommand {

    @Override
    public DocumentStatus newStatus() {
        return DocumentStatus.SUBMITTED;
    }

    @Override
    public DocumentAction action() {
        return DocumentAction.SUBMIT;
    }

    @Override
    public DocumentStatusCommand copyForDocumentNumbers(List<String> documentNumbers) {
        return new SubmitDocumentsCommand(
                this.initiator,
                documentNumbers,
                this.comment
        );
    }

}
