package com.nbtravel.presentation.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO: Nhận dữ liệu từ HTTP request body
 *
 * - Dùng record: bất biến, chỉ mang dữ liệu
 * - Bean Validation (@NotBlank, @Size) nằm ở đây — không phải ở domain
 *   vì đây là presentation concern (HTTP protocol validation)
 * - Validation nghiệp vụ sâu hơn nằm ở Value Objects (Email, PhoneNumber...)
 */
public record RegisterCollaboratorRequest(

        @NotBlank(message = "Họ tên không được để trống")
        @Size(min = 2, max = 100, message = "Họ tên phải từ 2 đến 100 ký tự")
        String fullName,

        @NotBlank(message = "Email không được để trống")
        String email,

        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 8, message = "Mật khẩu phải có ít nhất 8 ký tự")
        String password,

        @NotBlank(message = "Số điện thoại không được để trống")
        String phoneNumber
) {}