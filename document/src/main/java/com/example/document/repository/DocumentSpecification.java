package com.example.document.repository;

import com.example.document.domain.Document;
import com.example.document.dto.DocumentSearchDto;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

public interface DocumentSpecification {

    String AUTHOR_FIELD = "author";
    String STATUS_FIELD = "status";
    String CREATED_AT_FIELD = "createdAt";

    static Specification<Document> bySearch(DocumentSearchDto filter) {
        return (Root<Document> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (filter.author() != null) {
                predicate = cb.and(predicate, cb.equal(root.get(AUTHOR_FIELD), filter.author()));
            }

            if (filter.status() != null) {
                predicate = cb.and(predicate, cb.equal(root.get(STATUS_FIELD), filter.status()));
            }

            if (filter.period() != null) {
                DocumentSearchDto.DocumentCreationPeriod period = filter.period();
                if (period.from() != null) {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get(CREATED_AT_FIELD), period.from()));
                }
                if (period.to() != null) {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get(CREATED_AT_FIELD), period.to()));
                }
            }

            return predicate;
        };
    }

}
