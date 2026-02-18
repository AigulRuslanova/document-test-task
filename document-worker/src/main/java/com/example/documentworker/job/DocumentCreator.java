package com.example.documentworker.job;

import com.example.documentworker.client.DocumentClient;
import com.example.documentworker.config.DocumentProperties;
import com.example.documentworker.dto.CreateDocumentCommand;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DocumentCreator {

    private final DocumentProperties documentProperties;
    private final DocumentClient client;

    @PostConstruct
    public void createDocuments() {
        log.info("Creating {} documents", documentProperties.countToCreate());

        for(int i = 1; i <= documentProperties.countToCreate(); i++) {
            long startTime = System.currentTimeMillis();
            try {
                CreateDocumentCommand request = new CreateDocumentCommand(
                        documentProperties.author(),
                        documentProperties.namePrefix() + System.currentTimeMillis()
                );
                client.createDocument(request);
                log.info("Document {} created in {} ms", i, System.currentTimeMillis() - startTime);
            } catch (Exception e) {
                log.error("Failed to create document, iteration number {}", i, e);
            }
        }

    }

}
