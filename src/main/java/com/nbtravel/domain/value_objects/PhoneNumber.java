package com.nbtravel.domain.value_objects;

import com.nbtravel.domain.exceptions.InvalidPhoneNumberException;

/**
 * Value Object: PhoneNumber
 * - Validate số điện thoại Việt Nam (10 chữ số, bắt đầu bằng 0)
 */
public record PhoneNumber(String value) {

    private static final String VN_PHONE_REGEX = "^(0[3|5|7|8|9])+([0-9]{8})$";

    public PhoneNumber {
        if (value == null || value.isBlank()) {
            throw new InvalidPhoneNumberException("Số điện thoại không được để trống");
        }
        value = value.trim().replaceAll("\\s+", "");
        if (!value.matches(VN_PHONE_REGEX)) {
            throw new InvalidPhoneNumberException("Số điện thoại không hợp lệ: " + value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
