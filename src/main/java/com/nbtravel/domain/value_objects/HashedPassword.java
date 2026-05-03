package com.nbtravel.domain.value_objects;

import com.nbtravel.domain.exceptions.DomainException;

/**
 * Value Object: HashedPassword
 * - Chỉ lưu chuỗi đã hash, KHÔNG bao giờ lưu raw password
 * - Việc hash được thực hiện ở Infrastructure layer (BCryptPasswordEncoder)
 *   rồi truyền vào đây — Domain không phụ thuộc vào BCrypt
 */
public record HashedPassword(String value) {

    public HashedPassword {
        if (value == null || value.isBlank()) {
            throw new DomainException("Mật khẩu đã hash không được rỗng");
        }
    }

    @Override
    public String toString() {
        // Tuyệt đối không log ra giá trị hash
        return "[PROTECTED]";
    }
}