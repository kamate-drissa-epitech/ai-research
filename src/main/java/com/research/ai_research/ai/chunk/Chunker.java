package com.research.ai_research.ai.chunk;


import java.util.List;

public interface Chunker {
    List<Chunk> chunk(String extractedtext);
}
