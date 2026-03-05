package com.shopnow.exception;

public class UnauthorizedException extends AppException {
    public UnauthorizedException(String errorCode, String message) {
        super(errorCode, message, 401);
    }

    public UnauthorizedException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, 401, cause);
    }
}
