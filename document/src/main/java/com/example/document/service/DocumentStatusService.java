package com.example.document.service;

import com.example.document.dto.status.ApproveDocumentsCommand;
import com.example.document.dto.status.DocumentChangeStatusResultDto;
import com.example.document.dto.status.SubmitDocumentsCommand;

public interface DocumentStatusService {

    DocumentChangeStatusResultDto submitDocuments(SubmitDocumentsCommand command);

    DocumentChangeStatusResultDto approveDocuments(ApproveDocumentsCommand command);

}
