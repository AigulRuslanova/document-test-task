package com.example.document.controller;

import com.example.document.domain.Document;
import com.example.document.domain.DocumentStatus;
import com.example.document.dto.DocumentTestingRequest;
import com.example.document.dto.DocumentTestingResponse;
import com.example.document.dto.status.ApproveDocumentsCommand;
import com.example.document.dto.status.DocumentChangeStatusResult;
import com.example.document.dto.status.DocumentChangeStatusResultDto;
import com.example.document.repository.DocumentRepository;
import com.example.document.service.DocumentStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/v1/document-testing")
@RequiredArgsConstructor
public class DocumentTestController {

    private static final String SUCCESS_RESULT_MESSAGE = "Document %s approved successfully. Just one thread approved the document, all others failed";
    private static final String FAILURE_RESULT_MESSAGE = "Document %s approval failed. %d threads approved the document, but only one approval is expected";
    public static final String NOT_FOUND_MESSAGE = "Not found any documents in SUBMITTED status";

    private final DocumentStatusService documentStatusService;
    private final DocumentRepository documentRepository;

    @PostMapping
    public ResponseEntity<DocumentTestingResponse> testConcurrentApproving(@RequestBody @Valid DocumentTestingRequest request) {
        AtomicInteger successCounter = new AtomicInteger();
        AtomicInteger failureCounter = new AtomicInteger();

        String documentNumber = documentRepository.findFirstByStatus(DocumentStatus.SUBMITTED)
                .map(Document::getNumber)
                .orElse(null);

        if(documentNumber == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new DocumentTestingResponse(NOT_FOUND_MESSAGE));
        }

        Runnable runnable = createRunnable(documentNumber, request.attemptsCount(), successCounter, failureCounter);
        Thread[] threads = createThreads(request.threadsCount(), runnable);

        joinThreads(request, threads);

        if(successCounter.intValue() != 1) {
            DocumentTestingResponse response = new DocumentTestingResponse(FAILURE_RESULT_MESSAGE.formatted(documentNumber, successCounter.intValue()));
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        return ResponseEntity.ok(new DocumentTestingResponse(SUCCESS_RESULT_MESSAGE.formatted(documentNumber)));
    }

    private Runnable createRunnable(String documentNumber, int attemptsCount, AtomicInteger successCount, AtomicInteger failureCount) {
        return () -> {
            for(int i = 0; i < attemptsCount; i++) {
                ApproveDocumentsCommand command = new ApproveDocumentsCommand(
                        "Test initiator",
                        "Test comment",
                        List.of(documentNumber)
                );
                DocumentChangeStatusResultDto result = documentStatusService.approveDocuments(command);
                if(result.results().get(documentNumber) == DocumentChangeStatusResult.SUCCESS) {
                    successCount.incrementAndGet();
                } else {
                    failureCount.incrementAndGet();
                }
            }
        };
    }

    private static void joinThreads(DocumentTestingRequest request, Thread[] threads) {
        for(int i = 0; i < request.threadsCount(); i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static Thread[] createThreads(int count, Runnable runnable) {
        Thread[] threads = new Thread[count];
        for(int i = 0; i < count; i++) {
            threads[i] = new Thread(runnable);
            threads[i].start();
        }
        return threads;
    }

}
