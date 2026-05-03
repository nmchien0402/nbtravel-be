package com.nbtravel.application.dtos;

/**
 * Command DTO: Dữ liệu đầu vào cho use case đăng nhập
 * Dùng record: bất biến, chỉ mang data
 */
public record LoginCommand(
        String email,
        String password
) {}