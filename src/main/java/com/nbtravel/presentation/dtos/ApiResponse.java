package com.nbtravel.presentation.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

/**
 * Generic API Response Wrapper
 *
 * - Dùng record với generic type T
 * - Tất cả API đều trả về cùng cấu trúc JSON:
 *   {
 *     "success": true,
 *     "message": "...",
 *     "data": { ... },       // null nếu lỗi
 *     "timestamp": "..."
 *   }
 *
 * @JsonInclude(NON_NULL): Không serialize field null vào JSON
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp
) {
    /** Factory: Thành công có data */
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now());
    }

    /** Factory: Thành công không có data */
    public static <T> ApiResponse<T> ok(String message) {
        return new ApiResponse<>(true, message, null, LocalDateTime.now());
    }

    /** Factory: Thất bại */
    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now());
    }
}