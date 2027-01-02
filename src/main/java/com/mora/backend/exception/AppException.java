package com.mora.backend.exception;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException {
    private final ErrorCode errorCode;
    private final Object details;

    public AppException(ErrorCode errorCode) {
        this(errorCode, errorCode.getMessage());
    }

    public AppException(ErrorCode errorCode, String message) {
        this(errorCode, message, null);
    }

    public AppException(ErrorCode errorCode, String message, Object details) {
        super(message);
        this.details = details;
        this.errorCode = errorCode;
    }
}
