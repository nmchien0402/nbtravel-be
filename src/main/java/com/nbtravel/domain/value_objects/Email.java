package com.nbtravel.domain.value_objects;

import com.nbtravel.domain.exceptions.InvalidEmailException;

/**
 * Value Object: Email
 * - Bất biến (immutable) theo đúng DDD
 * - Tự validate tại constructor
 * - Dùng record vì chỉ mang dữ liệu, không có hành vi phức tạp
 */
public record Email(String value) {

    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$";

    // Compact constructor — tự động gán this.value = value
    public Email {
        if (value == null || value.isBlank()) {
            throw new InvalidEmailException("Email không được để trống");
        }
        value = value.trim().toLowerCase();
        if (!value.matches(EMAIL_REGEX)) {
            throw new InvalidEmailException("Email không đúng định dạng: " + value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
