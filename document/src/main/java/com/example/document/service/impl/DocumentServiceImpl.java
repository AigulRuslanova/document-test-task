package com.example.document.service.impl;

import com.example.document.config.DocumentProperties;
import com.example.document.domain.ApprovalRegistry;
import com.example.document.domain.Document;
import com.example.document.domain.DocumentHistory;
import com.example.document.domain.DocumentStatus;
import com.example.document.dto.CreateDocumentCommand;
import com.example.document.dto.DocumentDto;
import com.example.document.dto.DocumentNumbersDto;
import com.example.document.dto.DocumentSearchDto;
import com.example.document.dto.status.DocumentChangeStatusResult;
import com.example.document.dto.status.DocumentStatusCommand;
import com.example.document.exception.ConflictException;
import com.example.document.mapper.DocumentMapper;
import com.example.document.repository.DocumentNumberRepository;
import com.example.document.repository.DocumentRepository;
import com.example.document.repository.DocumentSpecification;
import com.example.document.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private static final String DOCUMENT_NUMBER_TEMPLATE = "%010d";

    private final DocumentRepository documentRepository;
    private final DocumentNumberRepository documentNumberRepository;
    private final DocumentProperties properties;
    private final DocumentMapper mapper;

    @Override
    @Transactional
    public DocumentDto createDocument(CreateDocumentCommand command) {
        Document document = Document.builder()
                .number(generateDocumentNumber())
                .author(command.author())
                .name(command.name())
                .build();

        document = documentRepository.saveAndFlush(document);

        return mapper.modelToDto(document);
    }

    private String generateDocumentNumber() {
        Long nextNumber = documentNumberRepository.getNextNumber();
        return properties.documentNumberPrefix() + String.format(DOCUMENT_NUMBER_TEMPLATE, nextNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDto findDocumentByNumber(String number) {
        return documentRepository.findByNumber(number)
                .map(mapper::modelToDto)
                .orElseThrow(() -> new NoSuchElementException("Document not found by number '%s'".formatted(number)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDto> searchDocuments(DocumentSearchDto search, Pageable pageable) {
        Page<Document> fetchedDocuments;
        if(pageable == null) {
            fetchedDocuments = new PageImpl<>(documentRepository.findAll(DocumentSpecification.bySearch(search)));
        } else {
            fetchedDocuments = documentRepository.findAll(DocumentSpecification.bySearch(search), pageable);
        }
        return fetchedDocuments.map(mapper::modelToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDto> searchDocuments(DocumentNumbersDto documentNumbersDto, Sort sort) {
        return documentRepository.findByNumberIn(documentNumbersDto.numbers(), sort)
                .stream()
                .map(mapper::modelToDto)
                .toList();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public DocumentChangeStatusResult changeDocumentStatus(String documentNumber, DocumentStatusCommand command) {
        try {
            Optional<Document> maybeExistingDocument = documentRepository.findByNumber(documentNumber);
            if(maybeExistingDocument.isEmpty()) {
                return DocumentChangeStatusResult.NOT_FOUND;
            }
            Document document = maybeExistingDocument.get();
            if(!document.getStatus().canTransitionTo(command.newStatus())) {
                return DocumentChangeStatusResult.CONFLICT;
            }
            document.setStatus(command.newStatus());
            createDocumentHistory(document, command);

            if(command.newStatus() == DocumentStatus.APPROVED) {
                createApproveRegistry(document, command);
            }

            documentRepository.flush();

            return DocumentChangeStatusResult.SUCCESS;
        } catch (ObjectOptimisticLockingFailureException | DataIntegrityViolationException e) {
            log.debug("Conflict while changing status for document '{}'", documentNumber, e);
            throw new ConflictException("Conflict while changing status for document", e);
        }
    }

    private void createApproveRegistry(Document document, DocumentStatusCommand command) {
        ApprovalRegistry approvalRegistry = ApprovalRegistry.builder()
                .documentNumber(document.getNumber())
                .documentName(document.getName())
                .approvedBy(command.initiator())
                .document(document)
                .build();
        document.setApprovalRegistry(approvalRegistry);
    }

    private void createDocumentHistory(Document document, DocumentStatusCommand command) {
        DocumentHistory documentHistory = DocumentHistory.builder()
                .initiator(command.initiator())
                .action(command.action())
                .comment(command.comment())
                .document(document)
                .build();
        documentHistory.setDocument(document);
        document.getHistory().add(documentHistory);
    }

}
