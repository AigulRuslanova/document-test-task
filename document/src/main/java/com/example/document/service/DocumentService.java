package com.example.document.service;

import com.example.document.dto.CreateDocumentCommand;
import com.example.document.dto.DocumentDto;
import com.example.document.dto.DocumentNumbersDto;
import com.example.document.dto.DocumentSearchDto;
import com.example.document.dto.status.DocumentChangeStatusResult;
import com.example.document.dto.status.DocumentStatusCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface DocumentService {

    DocumentDto createDocument(CreateDocumentCommand command);

    DocumentDto findDocumentByNumber(String number);

    Page<DocumentDto> searchDocuments(DocumentSearchDto search, Pageable pageable);

    List<DocumentDto> searchDocuments(DocumentNumbersDto documentNumbersDto, Sort sort);

    DocumentChangeStatusResult changeDocumentStatus(String documentNumber, DocumentStatusCommand command);

}
