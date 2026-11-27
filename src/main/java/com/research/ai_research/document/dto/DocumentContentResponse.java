package com.research.ai_research.document.dto;

import java.util.UUID;

public record DocumentContentResponse(
        String content,
        int offset,
        int length,
        int totalLength
) {

}
