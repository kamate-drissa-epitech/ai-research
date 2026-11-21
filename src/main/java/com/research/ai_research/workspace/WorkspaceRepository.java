package com.research.ai_research.workspace;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
    Optional<Workspace>  findByIdAndOwnerIdAndDeleteAtIsNull(
            UUID id, UUID ownerId
    );
    List<Workspace> findAllByOwnerIdAndDeleteAtIsNullOrderByCreateAtDesc(UUID ownerId);

    long countByOwnerIdAndDeletedAtIsNull(UUID id);

    @Query("select (count(w) > 0 ) from workspaces w "
    + "where w.ownerId =: ownerId and "
    + "lower(w.name) = lower(:name) and "
    + "w.deletedAt is null")
    boolean existsByOwnerAndName(@Param("ownerId") UUID ownerId,
                                 @Param("name") String name);


}
