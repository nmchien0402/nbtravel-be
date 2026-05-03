package com.nbtravel.infrastructure.security;

import com.nbtravel.domain.aggregates.User;
import com.nbtravel.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT Service: Generate & Validate Access Token
 *
 * - Dùng class vì có dependency (JwtProperties) và state (secretKey)
 * - Thư viện: io.jsonwebtoken:jjwt (JJWT)
 *
 * JWT Payload (claims) chứa:
 *   sub  : userId (UUID)
 *   email: user email
 *   role : COLLABORATOR | ADMIN | SUPER_ADMIN
 *   iat  : issued at
 *   exp  : expiration
 *
 * Thêm vào pom.xml:
 * <dependency>
 *   <groupId>io.jsonwebtoken</groupId>
 *   <artifactId>jjwt-api</artifactId>
 *   <version>0.12.6</version>
 * </dependency>
 * <dependency>
 *   <groupId>io.jsonwebtoken</groupId>
 *   <artifactId>jjwt-impl</artifactId>
 *   <version>0.12.6</version>
 *   <scope>runtime</scope>
 * </dependency>
 * <dependency>
 *   <groupId>io.jsonwebtoken</groupId>
 *   <artifactId>jjwt-jackson</artifactId>
 *   <version>0.12.6</version>
 *   <scope>runtime</scope>
 * </dependency>
 */
@Service
public class JwtService {

    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_ROLE  = "role";

    private final JwtProperties jwtProperties;
    private final SecretKey     secretKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        // Tạo SecretKey một lần duy nhất khi khởi tạo bean
        this.secretKey = Keys.hmacShaKeyFor(
                jwtProperties.secret().getBytes(StandardCharsets.UTF_8)
        );
    }

    // ─────────────────────────────────────────────────────────────────────
    // Generate Token
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Tạo JWT Access Token từ User domain object
     *
     * @param user Domain User aggregate
     * @return JWT token string
     */
    public String generateToken(User user) {
        var now        = new Date();
        var expiration = new Date(now.getTime() + jwtProperties.expirationMs());

        return Jwts.builder()
                .subject(user.getId().toString())           // sub = userId
                .claim(CLAIM_EMAIL, user.getEmail().value())
                .claim(CLAIM_ROLE, user.getRole().name())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(secretKey)
                .compact();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Validate & Extract
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Validate token hợp lệ (signature + expiration)
     *
     * @return true nếu token hợp lệ
     */
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Lấy userId từ token */
    public UUID extractUserId(String token) {
        return UUID.fromString(extractAllClaims(token).getSubject());
    }

    /** Lấy email từ token */
    public String extractEmail(String token) {
        return extractAllClaims(token).get(CLAIM_EMAIL, String.class);
    }

    /** Lấy role từ token */
    public String extractRole(String token) {
        return extractAllClaims(token).get(CLAIM_ROLE, String.class);
    }

    // ── Private Helpers ───────────────────────────────────────────────────

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}