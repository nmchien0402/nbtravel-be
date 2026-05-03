package com.nbtravel.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Đọc cấu hình JWT từ application.yml:
 *
 * app:
 *   jwt:
 *     secret: "your-256-bit-secret-key-here-must-be-long-enough"
 *     expiration-ms: 86400000   # 24 giờ = 24 * 60 * 60 * 1000
 *
 * - Dùng record: chỉ mang data config, bất biến sau khi load
 * - @ConfigurationProperties binding tự động từ Spring Boot
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String secret,
        long expirationMs
) {}