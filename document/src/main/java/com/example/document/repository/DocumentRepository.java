package com.example.document.repository;

import com.example.document.domain.Document;
import com.example.document.domain.DocumentStatus;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface DocumentRepository extends JpaRepository<Document, Long>, JpaSpecificationExecutor<Document> {

    @EntityGraph(attributePaths = "history")
    Optional<Document> findByNumber(String number);

    @EntityGraph(attributePaths = "history")
    List<Document> findByNumberIn(Set<String> numbers, Sort sort);

    @EntityGraph(attributePaths = "history")
    List<Document> findAll(Specification<Document> spec);

    @EntityGraph(attributePaths = "history")
    Page<Document> findAll(Specification<Document> spec, @NotNull Pageable pageable);

    Optional<Document> findFirstByStatus(DocumentStatus status);

}
