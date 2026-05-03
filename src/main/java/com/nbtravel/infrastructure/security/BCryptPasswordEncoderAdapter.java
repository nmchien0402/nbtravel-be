package com.nbtravel.infrastructure.security;

import com.nbtravel.application.interfaces.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Adapter: BCryptPasswordEncoderAdapter
 *
 * - Implement port `PasswordEncoder` từ application layer
 * - Wrap Spring Security BCryptPasswordEncoder
 * - Dùng class vì có trạng thái (delegate) và được Spring quản lý
 *
 * → Nhờ pattern này, nếu sau này đổi thuật toán hash (Argon2, SCrypt...),
 *   chỉ cần tạo Adapter mới, không đụng vào application hay domain layer
 */
@Component
public class BCryptPasswordEncoderAdapter implements PasswordEncoder {

    private final BCryptPasswordEncoder delegate = new BCryptPasswordEncoder();

    @Override
    public String encode(String rawPassword) {
        return delegate.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        return delegate.matches(rawPassword, encodedPassword);
    }
}