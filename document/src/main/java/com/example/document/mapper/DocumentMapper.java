package com.example.document.mapper;

import com.example.document.domain.Document;
import com.example.document.dto.DocumentDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = DocumentHistoryMapper.class)
public interface DocumentMapper {

    DocumentDto modelToDto(Document document);

}
