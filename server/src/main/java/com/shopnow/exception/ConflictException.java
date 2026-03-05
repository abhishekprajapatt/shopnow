package com.shopnow.exception;

public class ConflictException extends AppException {
    public ConflictException(String errorCode, String message) {
        super(errorCode, message, 409);
    }

    public ConflictException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, 409, cause);
    }
}
