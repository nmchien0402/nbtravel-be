package com.nbtravel.domain.value_objects;

import com.nbtravel.domain.exceptions.InvalidFullNameException;

/**
 * Value Object: FullName
 * - Validate họ tên không rỗng, độ dài hợp lệ
 */
public record FullName(String value) {

    private static final int MIN_LENGTH = 2;
    private static final int MAX_LENGTH = 100;

    public FullName {
        if (value == null || value.isBlank()) {
            throw new InvalidFullNameException("Họ tên không được để trống");
        }
        value = value.trim();
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new InvalidFullNameException(
                    "Họ tên phải từ %d đến %d ký tự".formatted(MIN_LENGTH, MAX_LENGTH)
            );
        }
    }

    @Override
    public String toString() {
        return value;
    }
}