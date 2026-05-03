package com.nbtravel.infrastructure.security;

import com.nbtravel.domain.repositories.UserRepository;
import com.nbtravel.domain.value_objects.Email;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT Authentication Filter
 *
 * - Extends OncePerRequestFilter: Spring đảm bảo chỉ chạy 1 lần/request
 * - Dùng class vì: có DI, override method, là Spring component
 * - Nằm trong infrastructure/security — infrastructure concern
 *
 * Flow mỗi request:
 * 1. Đọc header: Authorization: Bearer <token>
 * 2. Extract & validate token qua JwtService
 * 3. Load user từ DB kiểm tra còn ACTIVE không
 * 4. Set Authentication vào SecurityContext
 * 5. Tiếp tục filter chain
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX     = "Bearer ";
    private static final String AUTH_HEADER        = "Authorization";
    private static final String ROLE_PREFIX        = "ROLE_";

    private final JwtService     jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   UserRepository userRepository) {
        this.jwtService     = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // ── Step 1: Đọc Authorization header ─────────────────────────────
        final String authHeader = request.getHeader(AUTH_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            // Không có token → bỏ qua, để Spring Security xử lý (sẽ trả 401 nếu endpoint cần auth)
            filterChain.doFilter(request, response);
            return;
        }

        // ── Step 2: Extract token ─────────────────────────────────────────
        final String token = authHeader.substring(BEARER_PREFIX.length());

        if (!jwtService.isTokenValid(token)) {
            // Token invalid/expired → bỏ qua, Spring Security trả 401
            filterChain.doFilter(request, response);
            return;
        }

        // ── Step 3: Kiểm tra đã authenticate chưa (tránh xử lý lại) ──────
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        // ── Step 4: Load user từ DB — xác nhận user vẫn ACTIVE ───────────
        final String email = jwtService.extractEmail(token);

//        var userOptional = userRepository.findByEmail(new Email(email));

//        if (userOptional.isEmpty() || !userOptional.get().isActive()) {
//            // User bị xóa hoặc bị lock sau khi token được cấp → từ chối
//            filterChain.doFilter(request, response);
//            return;
//        }

//        var user = userOptional.get();

        // ── Step 5: Tạo Authentication object & đưa vào SecurityContext ───
        var authority      = new SimpleGrantedAuthority(ROLE_PREFIX + user.getRole().name());
        var authentication = new UsernamePasswordAuthenticationToken(
                user.getId(),           // principal = userId (UUID)
                null,                   // credentials = null (đã xác thực qua JWT)
                List.of(authority)      // authorities = [ROLE_COLLABORATOR | ROLE_ADMIN | ...]
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}