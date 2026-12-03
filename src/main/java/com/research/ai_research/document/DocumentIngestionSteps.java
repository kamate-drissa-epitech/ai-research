package com.research.ai_research.document;

import com.research.ai_research.ai.chunk.*;
import com.research.ai_research.document.storage.B2StorageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentIngestionSteps {

    private final DocumentRepository documentRepository;
    private final B2StorageService b2StorageService;
    private final Chunker chunker;
    private final DocumentChunkRepository documentChunkRepository;

    @Transactional
    public void chunk(UUID documentId) throws Exception {
        Document document = documentRepository.findByIdAndDeletedAtIsNull(documentId)
                .orElseThrow(null);

        if (document == null) {
            return;
        }

        String text = b2StorageService.getAsString(document.getStorageKey());

        List<Chunk> chunks = chunker.chunk(text);
        documentChunkRepository.deleteByDocumentId(documentId);
        documentChunkRepository.saveAll(
                chunks.stream()
                        .map(chunk -> DocumentChunk.from(documentId, chunk))
                        .toList()
        );

        document.setDocumentStatus(DocumentStatus.EMBEDDING);
        documentRepository.save(document);

    }
}
