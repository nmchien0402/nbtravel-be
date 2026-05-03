package com.nbtravel.application.dtos;

import java.util.UUID;

/**
 * Result DTO: Kết quả trả về sau khi đăng ký thành công
 *
 * - Dùng record: bất biến, chỉ mang dữ liệu
 * - Không trả về toàn bộ User domain object ra ngoài
 * - Không trả về password dù đã hash
 */
public record RegisterCollaboratorResult(
        UUID userId,
        String email,
        String fullName,
        String status,       // "PENDING"
        String message       // Thông báo hướng dẫn tiếp theo
) {}