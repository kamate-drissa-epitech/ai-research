package com.research.ai_research.workspace;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
    Optional<Workspace>  findByIdAndOwnerIdAndDeletedAtIsNull(
            UUID id, UUID ownerId
    );
    List<Workspace> findAllByOwnerIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID ownerId);

    long countByOwnerIdAndDeletedAtIsNull(UUID id);

    @Query("""
    SELECT (COUNT(w) > 0)
    FROM Workspace w
    WHERE w.ownerId = :ownerId
      AND LOWER(w.name) = LOWER(:name)
      AND w.deletedAt IS NULL
    """)
    boolean existsByOwnerAndName(@Param("ownerId") UUID ownerId,
                                 @Param("name") String name);


}
