package com.nbtravel.infrastructure.security;

import com.nbtravel.application.interfaces.TokenGenerator;
import com.nbtravel.domain.aggregates.User;
import com.nbtravel.infrastructure.config.JwtProperties;
import org.springframework.stereotype.Component;

/**
 * Adapter: JwtTokenGeneratorAdapter
 *
 * - Implement port TokenGenerator từ application layer
 * - Delegate thực tế cho JwtService
 * - Pattern giống BCryptPasswordEncoderAdapter:
 *   Application định nghĩa port → Infrastructure thực thi
 */
@Component
public class JwtTokenGeneratorAdapter implements TokenGenerator {

    private final JwtService      jwtService;
    private final JwtProperties jwtProperties;

    public JwtTokenGeneratorAdapter(JwtService jwtService,
                                    JwtProperties jwtProperties) {
        this.jwtService    = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Override
    public String generate(User user) {
        return jwtService.generateToken(user);
    }

    @Override
    public long getExpirationMs() {
        return jwtProperties.expirationMs();
    }
}