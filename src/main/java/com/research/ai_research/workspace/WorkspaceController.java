package com.research.ai_research.workspace;

import com.research.ai_research.common.ApiResponse;
import com.research.ai_research.security.CurrentUser;
import com.research.ai_research.workspace.dto.CreateWorkspaceRequest;
import com.research.ai_research.workspace.dto.UpdateWorkspaceRequest;
import com.research.ai_research.workspace.dto.WorkspaceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;


    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WorkspaceResponse> create(@CurrentUser UUID userId, @Valid @RequestBody CreateWorkspaceRequest request) throws Exception {

        Workspace workspace = workspaceService.create(userId, request);

        return ApiResponse.ok(
                WorkspaceResponse.from(workspace)
        );
    }

    @GetMapping()
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<WorkspaceResponse>> list(@CurrentUser UUID userId) throws Exception {

        List<Workspace> workspaces = workspaceService.listForOwner(userId);

        List<WorkspaceResponse> responses = workspaces.stream().map(
                WorkspaceResponse::from
        ).toList();
        return ApiResponse.ok(
                responses
        );
    }


    @GetMapping("/{wsId}")
    public ApiResponse<WorkspaceResponse> get(@CurrentUser UUID userId,
                                              @PathVariable UUID wsId) throws Exception {
        Workspace ws = workspaceService.get(wsId, userId);
        return ApiResponse.ok(
                WorkspaceResponse.from(ws)
        );
    }

    @PatchMapping("/{wsId}")
    public ApiResponse<WorkspaceResponse> update(@CurrentUser UUID userId,
                                                 @PathVariable UUID wsId,
                                                 @RequestBody UpdateWorkspaceRequest updateRequest) throws Exception {
        Workspace ws = workspaceService.update(userId, wsId, updateRequest);

        return ApiResponse.ok(
                WorkspaceResponse.from(ws)
        );
    }

    @DeleteMapping("/{wsId}")
    public ApiResponse<Void> delete(@CurrentUser UUID userId, @PathVariable UUID ws) throws Exception {
        workspaceService.delete(ws, userId);

        return ApiResponse.ok(null);
    }




}
