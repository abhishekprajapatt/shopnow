package com.shopnow.exception;

public class ResourceNotFoundException extends AppException {
    public ResourceNotFoundException(String errorCode, String message) {
        super(errorCode, message, 404);
    }

    public ResourceNotFoundException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, 404, cause);
    }
}
