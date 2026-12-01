
package com.research.ai_research.document;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    Optional<Document> findByIdAndWorkspace_OwnerIdAndDeletedAtIsNull(
            UUID id,
            UUID ownerId
    );

    Optional<Document> findByIdAndDeletedAtIsNull(
            UUID id
    );

    Optional<Document> findByIdAndWorkspace_IdAndChecksumSha256AndDeletedAtIsNull(
            UUID id,
            UUID workspaceId,
            String checksumSha256
    );

    Optional<Document> findByIdAndWorkspace_IdAndDeletedAtIsNull(
            UUID id,
            UUID workspaceId
    );

    @Query("""
        SELECT d FROM Document d
        WHERE d.workspace.id = :workspaceId
        AND d.deletedAt IS NULL
        AND (:documentStatus IS NULL OR d.documentStatus = :documentStatus)
        AND (:sourceType IS NULL OR d.sourceType = :sourceType)
        AND (
            :q IS NULL
            OR LOWER(d.displayName) LIKE LOWER(CONCAT('%', :q, '%'))
        )
    """)
    Page<Document> search(
            @Param("workspaceId") UUID workspaceId,
            @Param("documentStatus") DocumentStatus documentStatus,
            @Param("sourceType") SourceType sourceType,
            @Param("q") String q,
            Pageable pageable
    );
}
