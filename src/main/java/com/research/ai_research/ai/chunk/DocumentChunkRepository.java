package com.research.ai_research.ai.chunk;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, UUID> {
    List<DocumentChunk> findByDocumentIdOrderByChunkIndex(UUID documentId);

    long countByDocumentId(UUID documentId);

    @Modifying
    @Query("""
    DELETE FROM DocumentChunk c
    WHERE c.documentId = :documentId
    """)
    void deleteByDocumentId(@Param("documentId") UUID documentId);


}
