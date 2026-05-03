package com.nbtravel.application.dtos;

/**
 * Command DTO: Dữ liệu đầu vào cho use case đăng ký CTV
 *
 * - Dùng record vì chỉ mang dữ liệu thuần, bất biến
 * - Đây là raw input từ presentation layer, chưa qua validate domain
 * - Validation cơ bản (not null, not blank) nằm ở đây qua Bean Validation
 *   Validation nghiệp vụ (email format, phone format) nằm ở Value Objects
 */
public record RegisterCollaboratorCommand(
        String fullName,
        String email,
        String password,
        String phoneNumber
) {}