package com.example.document.dto.status;

import java.util.List;
import java.util.Map;

public record DocumentChangeStatusResultDto(
        Map<String, DocumentChangeStatusResult> results
) {

    public static DocumentChangeStatusResultDto errorResults(List<String> documentNumbers) {
        Map<String, DocumentChangeStatusResult> results = documentNumbers.stream()
                .collect(java.util.stream.Collectors.toMap(
                        docNum -> docNum,
                        docNum -> DocumentChangeStatusResult.ERROR
                ));
        return new DocumentChangeStatusResultDto(results);
    }

}
