package com.nbtravel.application.use_cases;

import com.nbtravel.application.dtos.LoginCommand;
import com.nbtravel.application.dtos.LoginResult;
import com.nbtravel.application.interfaces.PasswordEncoder;
import com.nbtravel.application.interfaces.TokenGenerator;
import com.nbtravel.domain.exceptions.AccountNotActiveException;
import com.nbtravel.domain.exceptions.InvalidCredentialsException;
import com.nbtravel.domain.exceptions.UserNotFoundException;
import com.nbtravel.domain.repositories.UserRepository;
import com.nbtravel.domain.value_objects.Email;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use Case: Đăng nhập
 *
 * Flow:
 * 1. Tìm user theo email
 * 2. Kiểm tra trạng thái tài khoản (PENDING/LOCKED → từ chối ngay)
 * 3. Verify password
 *    - Sai → recordFailedLogin() → nếu đủ 5 lần → tự lock → lưu DB
 *    - Đúng → recordSuccessLogin() → lưu DB → generate token
 * 4. Trả về LoginResult
 *
 * Lưu ý bảo mật:
 * - Không tiết lộ "email đúng nhưng sai password" (user not found cũng trả 401)
 * - Nhưng trả về remainingAttempts để UX tốt hơn khi đã tìm thấy user
 */
@Service
@Transactional
public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenGenerator  tokenGenerator;

    public LoginUseCase(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        TokenGenerator tokenGenerator) {
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenGenerator  = tokenGenerator;
    }

    public LoginResult execute(LoginCommand command) {

        // ── Step 1: Tạo Email Value Object (validate format) ──────────────
        var email = new Email(command.email());

        // ── Step 2: Tìm user theo email ───────────────────────────────────
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email.value()));

        // ── Step 3: Kiểm tra trạng thái tài khoản ────────────────────────
        // PENDING hoặc LOCKED → từ chối TRƯỚC khi check password
        // (tránh tốn thời gian bcrypt verify khi user không được phép login)
        if (!user.isActive()) {
            throw new AccountNotActiveException(user.getStatus().name());
        }

        // ── Step 4: Verify password ───────────────────────────────────────
        boolean passwordMatches = passwordEncoder.matches(
                command.password(),
                user.getPassword().value()
        );

        if (!passwordMatches) {
            // Ghi nhận lần sai → Aggregate tự quyết định có lock không
            boolean justLocked = user.recordFailedLogin();
            userRepository.update(user);  // Persist failedLoginCount + status mới

            if (justLocked) {
                // Bị lock ngay lần này → thông báo khác
                throw new AccountNotActiveException("LOCKED");
            }

            throw new InvalidCredentialsException(user.remainingLoginAttempts());
        }

        // ── Step 5: Đăng nhập thành công → reset counter ─────────────────
        user.recordSuccessLogin();
        userRepository.update(user);

        // ── Step 6: Generate JWT ──────────────────────────────────────────
        var token = tokenGenerator.generate(user);

        // ── Step 7: Trả kết quả ───────────────────────────────────────────
        return LoginResult.of(
                token,
                tokenGenerator.getExpirationMs(),
                user.getFullName().value(),
                user.getEmail().value(),
                user.getRole().name()
        );
    }
}