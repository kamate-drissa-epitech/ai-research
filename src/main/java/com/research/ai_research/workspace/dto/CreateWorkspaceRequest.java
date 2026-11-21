package com.research.ai_research.workspace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateWorkspaceRequest(

        @NotBlank @Size(max = 120)
        String name,

//        @NotBlank
        @Size(max = 500)
        String description
) {
}
