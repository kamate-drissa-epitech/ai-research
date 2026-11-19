package com.research.ai_research.common;

import java.time.Instant;

public record ApiResponse<T>(
        boolean success,
        T data,
        ApiError apiError,
        String traceId,
        Instant timestamp
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(
            true,
                data,
                null,
                null,
                Instant.now()
        );
    }

    public static <T> ApiResponse<T> ok(T data, String traceId) {
        return new ApiResponse<>(
                true,
                data,
                null,
                traceId,
                Instant.now()
        );
    }
}
