package com.example.documentworker.client;

import com.example.documentworker.dto.CreateDocumentCommand;
import com.example.documentworker.dto.DocumentUpdateCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class DocumentClientImpl implements DocumentClient {

    private static final String DOCUMENT_PATH = "/documents";

    private static final String SUBMIT_PATH = DOCUMENT_PATH + "/submit";
    private static final String APPROVE_PATH = DOCUMENT_PATH + "/approve";

    private final RestTemplate documentRestTemplate;

    @Override
    public void createDocument(CreateDocumentCommand request) {
        documentRestTemplate.postForEntity(DOCUMENT_PATH, request, Void.class);
    }

    @Override
    public void submitDocuments(DocumentUpdateCommand request) {
        documentRestTemplate.patchForObject(SUBMIT_PATH, request, Void.class);
    }

    @Override
    public void approveDocuments(DocumentUpdateCommand request) {
        documentRestTemplate.patchForObject(APPROVE_PATH, request, Void.class);
    }

}
