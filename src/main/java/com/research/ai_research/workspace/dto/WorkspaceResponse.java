package com.research.ai_research.workspace.dto;

import com.research.ai_research.workspace.Workspace;

import java.time.Instant;
import java.util.UUID;

public record WorkspaceResponse(
        UUID id,
        String name,
        String description,
        int docCount,
        int chatCount,
        long bytesUsed,
        Instant createdAt,
        Instant updateAt
) {
    public static WorkspaceResponse from(Workspace workspace) {
        return new WorkspaceResponse(
                workspace.getId(),
                workspace.getName(),
                workspace.getDescription(),
                workspace.getDocCount(),
                workspace.getChatCount(),
                workspace.getBytesUsed(),
                workspace.getCreatedAt(),
                workspace.getUpdatedAt()
        );
    }


}
