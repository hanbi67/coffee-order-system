package com.example.coffeeorder.common.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
public class ApiResponse<T> {
    private final boolean success;
    private final T data;
    private final String status;
    private final String message;

    private ApiResponse(boolean success, T data, String status, String message) {
        this.success = success;
        this.data = data;
        this.status = status;
        this.message = message;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, null);
    }

    public static <T> ApiResponse<T> fail(String status, String message) {
        return new ApiResponse<>(false, null, status, message);
    }
}
