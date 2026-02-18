package com.example.document.repository;

import com.example.document.domain.ApprovalRegistry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApproveRegistryRepository extends JpaRepository<ApprovalRegistry, Long> {

    List<ApprovalRegistry> findByDocumentNumberIn(List<String> documentNumbers);

}
