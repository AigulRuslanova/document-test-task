package com.example.document.controller;

import com.example.document.dto.CreateDocumentCommand;
import com.example.document.dto.DocumentDto;
import com.example.document.dto.DocumentNumbersDto;
import com.example.document.dto.DocumentSearchDto;
import com.example.document.dto.status.ApproveDocumentsCommand;
import com.example.document.dto.status.DocumentChangeStatusResultDto;
import com.example.document.dto.status.SubmitDocumentsCommand;
import com.example.document.service.DocumentService;
import com.example.document.service.DocumentStatusService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.example.document.controller.ControllerConstants.API;
import static com.example.document.controller.ControllerConstants.V1;

@RestController
@RequestMapping(API + V1 + "/documents")
@RequiredArgsConstructor
@Validated
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentStatusService documentStatusService;

    @PostMapping
    public ResponseEntity<DocumentDto> createDocument(@RequestBody @Valid CreateDocumentCommand command) {
        return ResponseEntity.ok(documentService.createDocument(command));
    }

    @GetMapping("/{number}")
    public ResponseEntity<DocumentDto> findDocumentByNumber(@PathVariable @NotBlank String number) {
        return ResponseEntity.ok(documentService.findDocumentByNumber(number));
    }

    @PostMapping("/by-numbers")
    public ResponseEntity<List<DocumentDto>> searchDocuments(
            @RequestBody @Valid DocumentNumbersDto documentNumbersDto,
            @SortDefault Sort sort
    ) {
        return ResponseEntity.ok(documentService.searchDocuments(documentNumbersDto, sort));
    }

    @PostMapping("/search")
    public ResponseEntity<Page<DocumentDto>> searchDocuments(
            @RequestBody DocumentSearchDto search,
            @PageableDefault Pageable pageable
    ) {
        return ResponseEntity.ok(documentService.searchDocuments(search, pageable));
    }

    @PatchMapping("/submit")
    public ResponseEntity<DocumentChangeStatusResultDto> submitDocuments(
            @RequestBody @Valid SubmitDocumentsCommand command
    ) {
        return ResponseEntity.ok(documentStatusService.submitDocuments(command));
    }

    @PatchMapping("/approve")
    public ResponseEntity<DocumentChangeStatusResultDto> approveDocuments(
            @RequestBody @Valid ApproveDocumentsCommand command
    ) {
        return ResponseEntity.ok(documentStatusService.approveDocuments(command));
    }

}
