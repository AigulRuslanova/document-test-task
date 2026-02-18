package com.example.documentworker.repository;

import com.example.documentworker.dto.DocumentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class DocumentRepository {

    public static final String SELECT_NUMBERS_BY_STATUS_SQL = "SELECT number FROM document WHERE status = ?";

    private final JdbcTemplate jdbcTemplate;

    public List<String> findDocumentNumbersByStatus(DocumentStatus status) {
        return jdbcTemplate.queryForList(SELECT_NUMBERS_BY_STATUS_SQL, String.class, status.name());
    }
}
