package com.research.ai_research.ai.chunk;

public record chunk(
        int chunkIndex,
        String content,
        int tokenCount,
        int charStart,
        int charEnd,
        Integer pageNumber

) {
}


