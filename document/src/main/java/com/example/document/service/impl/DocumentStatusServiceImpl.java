package com.example.document.service.impl;

import com.example.document.config.DocumentBatchProperties;
import com.example.document.dto.status.ApproveDocumentsCommand;
import com.example.document.dto.status.DocumentChangeStatusResult;
import com.example.document.dto.status.DocumentChangeStatusResultDto;
import com.example.document.dto.status.DocumentStatusCommand;
import com.example.document.dto.status.SubmitDocumentsCommand;
import com.example.document.exception.ConflictException;
import com.example.document.service.DocumentService;
import com.example.document.service.DocumentStatusService;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentStatusServiceImpl implements DocumentStatusService {

    private final DocumentService documentService;
    private final DocumentBatchProperties properties;
    private final ExecutorService documentAsyncExecutor;

    @Override
    public DocumentChangeStatusResultDto submitDocuments(SubmitDocumentsCommand command) {
        return changeDocumentsStatusAsync(command);
    }

    @Override
    public DocumentChangeStatusResultDto approveDocuments(ApproveDocumentsCommand command) {
        return changeDocumentsStatusAsync(command);
    }

    private DocumentChangeStatusResultDto changeDocumentsStatusAsync(DocumentStatusCommand command) {
        List<String> documentNumbers = command.documentNumbers().stream().distinct().toList();

        List<List<String>> chunks = Lists.partition(documentNumbers, properties.chunkSize());

       List<CompletableFuture<DocumentChangeStatusResultDto>> futures = chunks.stream()
               .map(chunk -> CompletableFuture.supplyAsync(() -> {
                   DocumentStatusCommand chunkCommand = command.copyForDocumentNumbers(chunk);
                   return changeDocumentsStatus(chunkCommand);
               }, documentAsyncExecutor).exceptionally(throwable -> {
                   log.error("Exception while async change status for chunk: ", throwable);
                   return DocumentChangeStatusResultDto.errorResults(chunk);
               }))
               .toList();

       CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

       return futures.stream()
               .map(CompletableFuture::join)
               .reduce(this::mergeResults)
               .orElse(new DocumentChangeStatusResultDto(Map.of()));
    }

    private DocumentChangeStatusResultDto changeDocumentsStatus(DocumentStatusCommand command) {
        Map<String, DocumentChangeStatusResult> results = new HashMap<>();
        for (String documentNumber : command.documentNumbers()) {
            DocumentChangeStatusResult result;
            try {
                result = documentService.changeDocumentStatus(documentNumber, command);
            } catch (ConflictException e) {
                result = DocumentChangeStatusResult.CONFLICT;
            } catch (Exception e) {
                log.error("Exception while changing status for document with number '{}'", documentNumber, e);
                result = DocumentChangeStatusResult.ERROR;
            }
            results.put(documentNumber, result);
        }
        return new DocumentChangeStatusResultDto(results);
    }

    private DocumentChangeStatusResultDto mergeResults(DocumentChangeStatusResultDto first, DocumentChangeStatusResultDto second) {
        Map<String, DocumentChangeStatusResult> mergedResults = new HashMap<>(first.results());

        second.results().forEach(mergedResults::putIfAbsent);

        return new DocumentChangeStatusResultDto(mergedResults);
    }

}
