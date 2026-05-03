package com.nbtravel.application.interfaces;

/**
 * Port: PasswordEncoder
 *
 * - Application layer định nghĩa interface này
 * - Infrastructure layer (BCryptPasswordEncoderAdapter) sẽ implement
 * - Giúp domain/application không phụ thuộc trực tiếp vào Spring Security
 */
public interface PasswordEncoder {

    /** Hash mật khẩu raw → trả về chuỗi đã hash */
    String encode(String rawPassword);

    /** Kiểm tra raw password khớp với hash không */
    boolean matches(String rawPassword, String encodedPassword);
}