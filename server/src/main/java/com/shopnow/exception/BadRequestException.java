package com.shopnow.exception;

public class BadRequestException extends AppException {
    public BadRequestException(String errorCode, String message) {
        super(errorCode, message, 400);
    }

    public BadRequestException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, 400, cause);
    }
}
