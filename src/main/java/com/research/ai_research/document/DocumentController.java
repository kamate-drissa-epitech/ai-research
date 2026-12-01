package com.research.ai_research.document;

import com.research.ai_research.common.ApiResponse;
import com.research.ai_research.document.dto.DocumentContentResponse;
import com.research.ai_research.document.dto.DocumentResponse;
import com.research.ai_research.document.dto.PageResponse;
import com.research.ai_research.document.dto.PresignedUrl;
import com.research.ai_research.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;


    @PostMapping("/api/v1/workspace/{wsId}/documents")
    public ApiResponse<DocumentResponse> upload(
            @CurrentUser UUID userId,
            @PathVariable UUID wsId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) String displayName
            ) throws Exception {
        Document doc = documentService.upload(wsId, userId, file, displayName);

        return ApiResponse.ok(
                DocumentResponse.from(doc)
        );
    }

    @GetMapping("/api/v1/workspace/{wsId}/documents")
    public ApiResponse<PageResponse<DocumentResponse>> list(
            @CurrentUser UUID userId,
            @PathVariable UUID wsId,
            @RequestParam(required = false) DocumentStatus status,
            @RequestParam(required = false) SourceType sourceType,
            @RequestParam(required = false) String q,
            Pageable pageable
    ) throws Exception {
        var page = documentService.search(wsId, userId, status, sourceType,q, pageable)
                .map(DocumentResponse::from);

        return ApiResponse.ok(
                PageResponse.of(page)
        );
    }

    @GetMapping("/api/v1/documents/{docId}")
    public ApiResponse<DocumentResponse> get(
            @CurrentUser UUID userId,
            @PathVariable UUID docId
    ) throws Exception {

        Document doc = documentService.get(docId, userId);
        return ApiResponse.ok(
                DocumentResponse.from(doc)
        );
    }

    @GetMapping("/api/v1/documents/{docId}/download")
    public ApiResponse<PresignedUrl> download(
            @CurrentUser UUID userId,
            @PathVariable UUID docId
    ) throws Exception {

        PresignedUrl url = documentService.presignedUrlDownload(docId, userId);
        log.info("URL {}: ", url);

        return ApiResponse.ok(
                url
        );
    }

    @GetMapping("/api/v1/documents/{docId}/content")
    public ApiResponse<DocumentContentResponse> content(
            @CurrentUser UUID userId,
            @PathVariable UUID docId,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "20000") int limit
    ) throws Exception {

        return ApiResponse.ok(
                documentService.getContent(docId, userId, offset, limit)
        );
    }

    @PostMapping("/api/v1/documents/{docId}/retry")
    public ApiResponse<DocumentResponse> retry(
            @CurrentUser UUID userId,
            @PathVariable UUID docId
    ) throws Exception {
        Document doc = documentService.retrieve(docId, userId);
        return ApiResponse.ok(
                DocumentResponse.from(doc)
        );
    }

    @DeleteMapping("/api/v1/documents/{docId}")
    public ApiResponse<Void> delete(
            @CurrentUser UUID userId,
            @PathVariable UUID docId
    ) throws Exception {
        documentService.delete(docId, userId);
        return ApiResponse.ok(
                null
        );
    }
}
