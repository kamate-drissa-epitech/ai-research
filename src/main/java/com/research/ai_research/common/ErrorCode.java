package com.research.ai_research.common;

import org.springframework.http.HttpStatus;


public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.UNPROCESSABLE_CONTENT),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    FILE_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
    FORBIDDEN(HttpStatus.FORBIDDEN),;


    private final HttpStatus httpStatus;


    ErrorCode(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
    }

    public HttpStatus status() {
        return httpStatus;
    }
}
