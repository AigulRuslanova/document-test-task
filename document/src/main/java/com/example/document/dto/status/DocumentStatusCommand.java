package com.example.document.dto.status;

import com.example.document.domain.DocumentAction;
import com.example.document.domain.DocumentStatus;

import java.util.List;

public interface DocumentStatusCommand {

    DocumentStatus newStatus();

    DocumentAction action();

    String initiator();

    List<String> documentNumbers();

    String comment();

    DocumentStatusCommand copyForDocumentNumbers(List<String> documentNumbers);

}
