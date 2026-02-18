package com.example.document.domain;

import java.util.Map;
import java.util.Set;

public enum DocumentStatus {
    DRAFT, SUBMITTED, APPROVED;

    private static final Map<DocumentStatus, Set<DocumentStatus>> allowedTransitions = Map.of(
            DRAFT, Set.of(SUBMITTED),
            SUBMITTED, Set.of(APPROVED),
            APPROVED, Set.of()
    );

    public boolean canTransitionTo(DocumentStatus newStatus) {
        return allowedTransitions.get(this).contains(newStatus);
    }

}
