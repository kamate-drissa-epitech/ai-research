package com.research.ai_research.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(
        String endpoint,
        String region,
        String bucketName,
        String keyId,
        String applicationKey,
        boolean pathStyleAccess,
        String keyPrefix
) {

}
