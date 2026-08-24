package com.example.security.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;
    private String path;
    private int statusCode;

    public static <T> ApiResponse<T> success(T data, String message, String path) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now(), path, 200);
    }

    public static <T> ApiResponse<T> error(String message, String path, int statusCode) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now(), path, statusCode);
    }

    // ✅ FIXED: Added return statement
    public static ApiResponse<Map<String, String>> errorWithData(String message, String path, int statusCode, Map<String, String> errors) {
        return new ApiResponse<>(false, message, errors, LocalDateTime.now(), path, statusCode);
    }
}