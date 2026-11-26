package com.research.ai_research.document.storage;

import com.research.ai_research.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class StorageKeyFactory {

    private static final Pattern UNSAFE_CHARACTER=Pattern.compile("[^A-Za-z0-9._-]");
    private static final int MAX_FILENAME_LENGTH  = 180;
    private final String keyPrefix;

    public StorageKeyFactory(StorageProperties storageProperties) {

        String prefix = storageProperties.keyPrefix();
        if (prefix == null ||  prefix.isBlank()) {
            this.keyPrefix  = "";
        }else {
            this.keyPrefix = prefix.endsWith("/") ? prefix : prefix + "/";
        }

    }

    public String documentPrefix(UUID workspaceId, UUID documentId) {
        return keyPrefix +
                "w/" + workspaceId +
                "d/" + documentId+
                "/";
    }

    public String originalKey(UUID workspaceId, UUID documentId, String filename) {
        return documentPrefix(workspaceId, documentId)
                + "original/"
                + sanitize(filename);
    }

//    public String extractedKey

    private String sanitize(String filename) {
        if (filename == null || filename.isBlank()) {
            return "file";
        }
        String cleaned = UNSAFE_CHARACTER.matcher(filename).replaceAll("_");
        return cleaned.length() > MAX_FILENAME_LENGTH
                ? cleaned.substring(0, MAX_FILENAME_LENGTH)
                : cleaned;
    }


}
