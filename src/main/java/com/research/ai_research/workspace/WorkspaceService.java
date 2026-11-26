package com.research.ai_research.workspace;

import com.research.ai_research.document.Document;
import com.research.ai_research.workspace.dto.CreateWorkspaceRequest;
import com.research.ai_research.workspace.dto.UpdateWorkspaceRequest;
import com.research.ai_research.workspace.dto.WorkspaceResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkspaceService {
    private final WorkspaceRepository workspaceRepository;

    public Workspace create(
            UUID ownerId, CreateWorkspaceRequest request
    ) throws Exception{

        // Check user have workspace with the same name
        if (workspaceRepository.existsByOwnerAndName(
                ownerId,
                request.name()
        )) {
            throw new Exception("Workspace with that name already exists");
        }
        Workspace ws = Workspace.create(
                ownerId, request.name(), request.description()
        );

        return workspaceRepository.save(ws);

    }

    public List<Workspace> listForOwner(UUID ownerId) {
        return workspaceRepository.findAllByOwnerIdAndDeletedAtIsNullOrderByCreatedAtDesc(ownerId);
    }

    public Workspace get(UUID workspaceId, UUID ownerId) throws Exception {
        return workspaceRepository.findByIdAndOwnerIdAndDeletedAtIsNull(
                workspaceId, ownerId
        ).orElseThrow(() -> new  Exception("Workspace not exists"));
    }

    public Workspace update(
            UUID ownerId,
            UUID workspaceId,
            UpdateWorkspaceRequest request
    ) throws Exception {
        Workspace ws = get(workspaceId, ownerId);

        if (request.name() != null && !request.name().equals(ws.getName())) {
            if (workspaceRepository.existsByOwnerAndName(ownerId,request.name())) {
                throw new Exception("Workspace already exists with name");
            }
            ws.setName(request.name());
        }
        if (request.description() != null) {
            ws.setDescription(request.description());
        }

        return workspaceRepository.save(ws);
    }

    public void delete(UUID workspaceId, UUID ownerId) throws Exception {
        Workspace ws = get(workspaceId, ownerId);
        ws.softDelete();
        workspaceRepository.save(ws);

    }

    public void ajustCounters(UUID workspaceId,
                                   int docDelta,
                                   long bytesDelta
                                   ) throws Exception {
        Workspace ws = workspaceRepository.findById(
                workspaceId
        ).orElseThrow(() -> new Exception("Workspace not exists"));

        ws.setDocCount(Math.max(0, ws.getDocCount() + docDelta));
        ws.setBytesUsed(Math.max(0, ws.getBytesUsed() + bytesDelta));
        workspaceRepository.save(ws);

    }
}
