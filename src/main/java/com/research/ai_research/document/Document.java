package com.research.ai_research.document;

import com.research.ai_research.common.SoftDeletableEntity;
import com.research.ai_research.workspace.Workspace;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Document extends SoftDeletableEntity {

    @ManyToOne
    @JoinColumn(name = "workspace_id")
    private Workspace workspace;

    @Column(nullable = false)
    private UUID uploadedBy;

    @Column(nullable = false)
    private String displayName;

//    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private SourceType sourceType;

    @Column(nullable = false)
    private String mineType;

    @Column(nullable = false)
    private long sizeByte;

    @Column(nullable = false)
    private String checksumSha256;

    @Column(nullable = false)
    private String storageBucket;

    @Column(nullable = false)
    private String storageKey;

    private String extractedKey;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private DocumentStatus documentStatus = DocumentStatus.PENDING;

    private Integer pageCount;

    private Integer charCount;

    private String errorCode;

    private String errorMessage;

    public static Document create(
            Workspace ws,
            UUID uploadedBy,
            String displayName,
            String originalFileName,
            SourceType sourceType,
            String mineType,
            long sizeByte,
            String checksumSha256,
            String storageBucket,
            String storageKey

    ) {
        Document document = new Document();
        document.setWorkspace(ws);
        document.setUploadedBy(uploadedBy);
        document.setDisplayName(displayName);
        document.setOriginalFileName(originalFileName);
        document.setSourceType(sourceType);
        document.setMineType(mineType);
        document.setSizeByte(sizeByte);
        document.setChecksumSha256(checksumSha256);
        document.setStorageBucket(storageBucket);
        document.setStorageKey(storageKey);

        return document;
    }

    public void markFailed(String code, String message) {
        this.documentStatus = DocumentStatus.FAILED;
        this.errorCode = code;
        this.errorMessage = message;

    }


}
