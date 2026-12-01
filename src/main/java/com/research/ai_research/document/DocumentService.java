package com.research.ai_research.document;

import com.research.ai_research.config.StorageProperties;
import com.research.ai_research.document.dto.DocumentContentResponse;
import com.research.ai_research.document.dto.PresignedUrl;
import com.research.ai_research.document.storage.B2StorageService;
import com.research.ai_research.document.storage.StorageKeyFactory;
import com.research.ai_research.workspace.Workspace;
import com.research.ai_research.workspace.WorkspaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final WorkspaceService workspaceService;
    private final DocumentValidator documentValidator;
    private final LimitsProperties limitsProperties;
    private final DocumentRepository documentRepository;
    private final StorageProperties storageProperties;
    private final StorageKeyFactory storageKeyFactory;
    private final B2StorageService b2StorageService;
    private final  static Duration DOWNLOAD_TTL = Duration.ofMinutes(10);

    public Document upload(UUID workspaceId,
                           UUID ownerId,
                           MultipartFile file,
                           String displayNameOverride
                           ) throws Exception {
        Workspace workspace = workspaceService.get(workspaceId, ownerId);
        DocumentValidator.ValidatedUpload validated = documentValidator.validate(file);

        assertWithInQuota(workspace, validated.sizeBytes());

        Document existing = documentRepository
                .findByIdAndWorkspace_IdAndChecksumSha256AndDeletedAtIsNull(ownerId, workspaceId,validated.checksumSha256())
                .orElse(null);

        if (existing != null) {
            return existing;
        }
        String displayName = displayNameOverride != null && displayNameOverride.isBlank()
                ? displayNameOverride : file.getOriginalFilename();

        log.info("Bucket {}", storageProperties.bucketName());
        Document document = Document.create(
                workspace,
                ownerId,
                displayName,
                file.getOriginalFilename(),
                validated.sourceType(),
                validated.mineType(),
                validated.sizeBytes(),
                validated.checksumSha256(),
                storageProperties.bucketName(),
                "pending"
        );

        document = documentRepository.save(document);

        String storageKey = storageKeyFactory
                .originalKey(workspaceId,document.getId(),file.getOriginalFilename());

        document.setStorageKey(storageKey);

        String contentType = file.getContentType() != null
                ? file.getContentType() : validated.mineType();

        try {
            b2StorageService.put(storageKey,
                    file.getInputStream(),
                    file.getSize(),
                    contentType);
        } catch (IOException e) {
            document.markFailed("STORAGE_WRITE_FAILED",
                    "couldn't upload file"
                    );
            documentRepository.save(document);
            throw new UncheckedIOException(e);
        }

        document.setDocumentStatus(DocumentStatus.UPLOADED);
        documentRepository.save(document);

        workspaceService.ajustCounters(workspaceId,
                1,
                validated.sizeBytes()
                );

        // Document injection
        return  document;
    }

    public Document get(UUID documentId, UUID ownerId) throws Exception {
        return documentRepository.findByIdAndWorkspace_OwnerIdAndDeletedAtIsNull(
                documentId, ownerId
        ).orElseThrow(() -> new Exception("Document not found"));
    }

    public Page<Document> search(UUID workspaceId,
                                 UUID ownerId,
                                 DocumentStatus status,
                                 SourceType sourceType,
                                 String q,
                                 Pageable pageable
                                 ) throws Exception {
        workspaceService.get(workspaceId, ownerId);
        String normalizedQ = q == null ? "": q;
        return documentRepository.search(
                workspaceId,
                status,
                sourceType,
                normalizedQ,
                pageable
        );
    }

    public DocumentContentResponse getContent(
            UUID documentId,
            UUID ownerId,
            int offset,
            int limit
    ) throws Exception {
        Document doc = get(documentId, ownerId);
        if (doc.getDocumentStatus() != DocumentStatus.READY
        || doc.getExtractedKey() == null) {
            throw new Exception("This document hasn't finish processing yet");
        }

        String full = b2StorageService.getAsString(doc.getExtractedKey());
        int from = Math.min(Math.max(offset, 0), full.length());
        int to = Math.max(from + Math.max(limit, 0), full.length());
        String content = full.substring(from, to);


        return  new DocumentContentResponse(
                content, from,to - from, full.length()
        );
    }

    public Document retrieve(UUID documentId, UUID ownerId) throws Exception {
        Document doc = get(documentId, ownerId);

        if (doc.getDocumentStatus() != DocumentStatus.FAILED) {
            throw new Exception("Only failed document can be retrieve");
        }

        doc.setDocumentStatus(DocumentStatus.UPLOADED);
        doc.setErrorCode(null);
        doc.setErrorMessage(null);
        documentRepository.save(doc);

        // TODO Injection step
        return doc;
    }


    public void delete(UUID documentId, UUID ownerId) throws Exception {
        Document doc = get(documentId, ownerId);
        doc.softDelete();
        documentRepository.save(doc);

        // TODO delete chat related to this doc
        //  TODO delete doc chunk
        workspaceService.ajustCounters(doc.getWorkspace().getId(),
                -1,
                - doc.getSizeByte()
                );

        // TODO delete vector embedding



    }

    public PresignedUrl presignedUrlDownload(
            UUID documentId,
            UUID ownerId
    ) throws Exception {
        Document doc = get(documentId, ownerId);
        log.info("DocId {} : ", documentId);
        log.info("Doc: {}" , doc.getStorageKey());
        return b2StorageService.presignedGet(doc.getStorageKey(), DOWNLOAD_TTL);
    }

    private void assertWithInQuota(Workspace workspace, Long additionalBytes) throws Exception {
        long limit = limitsProperties.workspaceBytes();

        if (workspace.getBytesUsed() + additionalBytes > limit) {
            throw new Exception("This workspace limit is only " + limit);
        }
    }
}
