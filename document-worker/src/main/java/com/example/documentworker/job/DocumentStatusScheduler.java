package com.example.documentworker.job;

import com.example.documentworker.client.DocumentClient;
import com.example.documentworker.config.DocumentProperties;
import com.example.documentworker.dto.DocumentStatus;
import com.example.documentworker.dto.DocumentUpdateCommand;
import com.example.documentworker.repository.DocumentRepository;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DocumentStatusScheduler {

    private final DocumentProperties properties;
    private final DocumentClient client;
    private final DocumentRepository documentRepository;

    @Scheduled(cron = "${app.document.cron.submit}")
    public void submitDocuments() {
        List<String> documentNumbers = documentRepository.findDocumentNumbersByStatus(DocumentStatus.DRAFT);
        log.info("Documents to submit count: {}", documentNumbers.size());

        if(documentNumbers.isEmpty()) {
            log.info("No documents to submit");
            return;
        }

        List<List<String>> batches = Lists.partition(documentNumbers, properties.countToSubmit());

        for(List<String> batch : batches) {
            try {
                long startTime = System.currentTimeMillis();
                DocumentUpdateCommand request = new DocumentUpdateCommand(
                        properties.author(),
                        "Submitting documents at " + startTime,
                        batch
                );
                client.submitDocuments(request);
                log.info("Submitted {} documents in {} ms", batch.size(), System.currentTimeMillis() - startTime);
            } catch (Exception e) {
                log.error("Failed to submit documents: ", e);
            }
        }
    }

    @Scheduled(cron = "${app.document.cron.approve}")
    public void approveDocuments() {
        List<String> documentNumbers = documentRepository.findDocumentNumbersByStatus(DocumentStatus.SUBMITTED);

        log.info("Documents to approve count: {}", documentNumbers.size());

        if(documentNumbers.isEmpty()) {
            log.info("No documents to approve");
            return;
        }

        List<List<String>> batches = Lists.partition(documentNumbers, properties.countToApprove());

        for (List<String> batch : batches) {
            try {
                long startTime = System.currentTimeMillis();
                DocumentUpdateCommand request = new DocumentUpdateCommand(
                        properties.author(),
                        "Approving documents at " + startTime,
                        batch
                );
                client.approveDocuments(request);
                log.info("Approved {} documents in {} ms", batch.size(), System.currentTimeMillis() - startTime);
            } catch (Exception e) {
                log.error("Failed to approve documents: ", e);
            }
        }
    }

}
