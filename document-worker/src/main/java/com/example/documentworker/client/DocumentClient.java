package com.example.documentworker.client;

import com.example.documentworker.dto.CreateDocumentCommand;
import com.example.documentworker.dto.DocumentUpdateCommand;
import org.springframework.web.bind.annotation.RequestBody;

public interface DocumentClient {

    void createDocument(@RequestBody CreateDocumentCommand request);

    void submitDocuments(@RequestBody DocumentUpdateCommand request);

    void approveDocuments(DocumentUpdateCommand request);

}
