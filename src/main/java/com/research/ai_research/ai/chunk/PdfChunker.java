package com.research.ai_research.ai.chunk;

import com.research.ai_research.ai.token.TokenCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PdfChunker implements Chunker{
    private static final  int TARGET_CHUNK_TOKEN = 500;
    private static final int MIN_CHUNK_SIZE_CHARS = 200;
    private final TokenCounter tokenCounter;

    private final TokenTextSplitter splitter = TokenTextSplitter
            .builder()
            .withChunkSize(TARGET_CHUNK_TOKEN)
            .withMinChunkSizeChars(MIN_CHUNK_SIZE_CHARS)
            .build();


    @Override
    public List<Chunk> chunk(String extractedtext) {

        List<Chunk> chunks = new ArrayList<>();
        String[] pages = extractedtext.split("\f" ,-1);
        int pageOffset = 0;
        int chunkIndex = 0;

        for (int i = 0; i < pages.length; i++) {
            String pageText = pages[i];
            chunkIndex = chunkPage(pageText, pageOffset, i + 1, chunkIndex, chunks);
            pageOffset += pageText.length() + 1;
        }

        return chunks;
    }

    private int chunkPage(
            String pageText,
            int pageOffset,
            int pageNumber,
            int chunkIndex,
            List<Chunk> chunks

    ) {
        if (pageText.isBlank()) {
            return chunkIndex;
        }

        int cursor = 0;
        Document document = new Document(pageText);
        List<Document> newChunks  = splitter.split(document);


        for (Document piece : newChunks) {
            String content = piece.getText();
            int start = pageText.indexOf(content, cursor);

            if (start< 0) {
                throw new IllegalStateException("The start must be greater than 0");

            }
            int end = start + content.length();
            Chunk chunk = new Chunk(
                    chunkIndex++,
                    content,
                    tokenCounter.count(content),
                    pageOffset+start,
                    pageOffset + end,
                    pageNumber
            );
            chunks.add(chunk);
            cursor = end;

        }

        return chunkIndex;
    }
}

