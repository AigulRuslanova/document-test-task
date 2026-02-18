package com.example.document.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class DocumentNumberRepository {

    public static final String NEXT_SEQ_VALUE_SQL = "select nextval('document_number_seq')";

    private final JdbcTemplate jdbcTemplate;

    public Long getNextNumber() {
        return jdbcTemplate.queryForObject(NEXT_SEQ_VALUE_SQL, Long.class);
    }

}