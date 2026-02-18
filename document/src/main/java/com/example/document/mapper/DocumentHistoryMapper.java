package com.example.document.mapper;

import com.example.document.domain.DocumentHistory;
import com.example.document.dto.DocumentHistoryDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DocumentHistoryMapper {

    @SuppressWarnings("unused")
    List<DocumentHistoryDto> modelToDto(List<DocumentHistory> history);

}
