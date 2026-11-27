package com.research.ai_research.document.dto;

import com.research.ai_research.document.Document;
import com.research.ai_research.document.SourceType;

import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(
        UUID documentId,
        String displayName,
        String originalFileName,
        String sourceType,
        String mineType,
        long sizeByte,
        String status,
        Integer pageCount,
        Integer chatCount,
        String errorCode,
        String errorMessage,
        Instant createdAt,
        Instant updatedAt
) {

    public static DocumentResponse from(Document doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getDisplayName(),
                doc.getOriginalFileName(),
                doc.getSourceType().name(),
                doc.getMineType(),
                doc.getSizeByte(),
                doc.getDocumentStatus().name(),
                doc.getPageCount(),
                doc.getCharCount(),
                doc.getErrorCode(),
                doc.getErrorMessage(),
                doc.getCreatedAt(),
                doc.getUpdatedAt()
        );
    }
}
