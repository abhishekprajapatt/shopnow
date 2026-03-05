package com.shopnow.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private T data;
    private String message;
    private boolean success;
    private String code;

    public ApiResponse(T data, String message, boolean success) {
        this.data = data;
        this.message = message;
        this.success = success;
    }

    // convenience constructors for message-first usage
    public ApiResponse(String message, boolean success) {
        this.data = null;
        this.message = message;
        this.success = success;
    }

    public ApiResponse(String message, boolean success, String code) {
        this.data = null;
        this.message = message;
        this.success = success;
        this.code = code;
    }
}