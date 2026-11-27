package com.research.ai_research.document.dto;

import java.time.Instant;

public record PresignedUrl(
        String url, Instant expireAt
) {
}
