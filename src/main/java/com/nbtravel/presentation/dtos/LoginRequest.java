package com.nbtravel.presentation.dtos;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO: Nhận dữ liệu đăng nhập từ HTTP request body
 * Dùng record: bất biến, chỉ mang data
 */
public record LoginRequest(

        @NotBlank(message = "Email không được để trống")
        String email,

        @NotBlank(message = "Mật khẩu không được để trống")
        String password
) {}