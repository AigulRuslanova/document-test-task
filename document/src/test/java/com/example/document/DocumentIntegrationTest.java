package com.example.document;

import com.example.document.domain.ApprovalRegistry;
import com.example.document.dto.CreateDocumentCommand;
import com.example.document.dto.DocumentDto;
import com.example.document.dto.status.ApproveDocumentsCommand;
import com.example.document.dto.status.DocumentChangeStatusResult;
import com.example.document.dto.status.DocumentChangeStatusResultDto;
import com.example.document.dto.status.SubmitDocumentsCommand;
import com.example.document.repository.ApproveRegistryRepository;
import com.example.document.service.DocumentService;
import com.example.document.service.DocumentStatusService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(classes = DocumentApplication.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DocumentIntegrationTest {

    @SuppressWarnings("resource")
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("testdb")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private DocumentService documentService;

    @Autowired
    private DocumentStatusService documentStatusService;

    @Autowired
    private ApproveRegistryRepository approveRegistryRepository;

    private static String docNumber1;
    private static String docNumber2;

    @Test
    @Order(1)
    void testCreateDocuments() {
        CreateDocumentCommand cmd1 = new CreateDocumentCommand("Alice", "Document-1");
        CreateDocumentCommand cmd2 = new CreateDocumentCommand("Bob", "Document-2");

        DocumentDto dto1 = documentService.createDocument(cmd1);
        DocumentDto dto2 = documentService.createDocument(cmd2);

        docNumber1 = dto1.number();
        docNumber2 = dto2.number();

        assertThat(dto1.name()).isEqualTo("Document-1");
        assertThat(dto2.name()).isEqualTo("Document-2");

        // Проверяем, что документы реально в БД
        DocumentDto fetched1 = documentService.findDocumentByNumber(docNumber1);
        DocumentDto fetched2 = documentService.findDocumentByNumber(docNumber2);

        assertThat(fetched1).isNotNull();
        assertThat(fetched2).isNotNull();
    }

    @Test
    @Order(2)
    void testSubmitDocuments() {
        // Переводим docNumber1 в SUBMITTED, docNumber2 оставляем DRAFT
        SubmitDocumentsCommand submitCmd = new SubmitDocumentsCommand( "tester", List.of(docNumber1, "NON_EXISTENT_DOC"), "some comment");
        DocumentChangeStatusResultDto resultDto = documentStatusService.submitDocuments(submitCmd);

        Map<String, DocumentChangeStatusResult> results = resultDto.results();
        assertThat(results).containsKeys(docNumber1, "NON_EXISTENT_DOC");

        assertThat(results.get(docNumber1)).isEqualTo(DocumentChangeStatusResult.SUCCESS);
        assertThat(results.get("NON_EXISTENT_DOC")).isEqualTo(DocumentChangeStatusResult.NOT_FOUND);
    }

    @Test
    @Order(3)
    void testSubmitDocumentsInvalidTransition() {
        // Попытка submit для документа, который уже SUBMITTED
        SubmitDocumentsCommand submitCmd = new SubmitDocumentsCommand( "tester", List.of(docNumber1), "some comment");
        DocumentChangeStatusResultDto resultDto = documentStatusService.submitDocuments(submitCmd);

        Map<String, DocumentChangeStatusResult> results = resultDto.results();
        assertThat(results).containsKey(docNumber1);
        assertThat(results.get(docNumber1)).isEqualTo(DocumentChangeStatusResult.CONFLICT);
    }

    @Test
    @Order(4)
    void testApproveDocuments() {
        // Для approve оба документа должны быть в SUBMITTED
        SubmitDocumentsCommand prepareCmd = new SubmitDocumentsCommand("tester", List.of(docNumber1, "NON_EXISTENT_DOC"), "some comment");
        documentStatusService.submitDocuments(prepareCmd);

        ApproveDocumentsCommand approveCmd = new ApproveDocumentsCommand( "approver", "approval comment", List.of(docNumber1, docNumber2, "NON_EXISTENT_DOC"));
        DocumentChangeStatusResultDto approveResult = documentStatusService.approveDocuments(approveCmd);

        Map<String, DocumentChangeStatusResult> results = approveResult.results();
        assertThat(results).containsKeys(docNumber1, "NON_EXISTENT_DOC");

        assertThat(results.get(docNumber1)).isEqualTo(DocumentChangeStatusResult.SUCCESS);
        assertThat(results.get("NON_EXISTENT_DOC")).isEqualTo(DocumentChangeStatusResult.NOT_FOUND);

        List<ApprovalRegistry> approvalRegistryList = approveRegistryRepository.findByDocumentNumberIn(List.of(docNumber1));
        assertThat(approvalRegistryList).hasSize(1);
        assertThat(approvalRegistryList.getFirst().getDocumentNumber()).isEqualTo(docNumber1);
    }

    @Test
    @Order(5)
    void testApproveDocumentsInvalidTransition() {
        // Попытка approve для документа, который уже APPROVED
        ApproveDocumentsCommand approveCmd = new ApproveDocumentsCommand( "approver", "approval comment", List.of(docNumber1));
        DocumentChangeStatusResultDto approveResult = documentStatusService.approveDocuments(approveCmd);

        Map<String, DocumentChangeStatusResult> results = approveResult.results();
        assertThat(results).containsKey(docNumber1);
        assertThat(results.get(docNumber1)).isEqualTo(DocumentChangeStatusResult.CONFLICT);
    }

}