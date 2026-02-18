package com.example.document.dto.status;

import com.example.document.domain.DocumentAction;
import com.example.document.domain.DocumentStatus;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record ApproveDocumentsCommand(
        @NotBlank String initiator,
        String comment,
        List<@NotBlank String> documentNumbers
) implements DocumentStatusCommand {

    @Override
    public DocumentStatus newStatus() {
        return DocumentStatus.APPROVED;
    }

    @Override
    public DocumentAction action() {
        return DocumentAction.APPROVE;
    }

    @Override
    public DocumentStatusCommand copyForDocumentNumbers(List<String> documentNumbers) {
        return new ApproveDocumentsCommand(
                this.initiator,
                this.comment,
                documentNumbers
        );
    }

}
