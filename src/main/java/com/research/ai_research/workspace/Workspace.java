package com.research.ai_research.workspace;

import com.research.ai_research.common.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "workspaces")
public class Workspace extends SoftDeletableEntity {

    @Column(nullable = false)
    private UUID ownerId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private int docCount = 0;

    @Column(nullable = false)
    private int chatCount = 0;

    @Column(nullable = false)
    private long bytesUsed = 0;

    private static Workspace create(UUID ownerId,
                                    String name,
                                    String description) {
        Workspace workspace = new Workspace();
        workspace.setOwnerId(ownerId);
        workspace.setName(name);
        workspace.setDescription(description);

        return workspace;
    }










}
