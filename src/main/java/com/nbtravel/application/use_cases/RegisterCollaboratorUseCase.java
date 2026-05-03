package com.nbtravel.application.use_cases;

import com.nbtravel.application.dtos.RegisterCollaboratorCommand;
import com.nbtravel.application.dtos.RegisterCollaboratorResult;
import com.nbtravel.application.interfaces.PasswordEncoder;
import com.nbtravel.domain.aggregates.User;
import com.nbtravel.domain.exceptions.EmailAlreadyExistsException;
import com.nbtravel.domain.repositories.UserRepository;
import com.nbtravel.domain.value_objects.Email;
import com.nbtravel.domain.value_objects.FullName;
import com.nbtravel.domain.value_objects.HashedPassword;
import com.nbtravel.domain.value_objects.PhoneNumber;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use Case: Đăng ký tài khoản CTV
 *
 * - Dùng class (không dùng record) vì:
 *   + Có dependency injection (UserRepository, PasswordEncoder)
 *   + Có @Transactional
 *   + Chứa application logic (orchestration), không chỉ mang data
 *
 * - Use case chỉ:
 *   1. Validate email chưa tồn tại (application rule)
 *   2. Tạo Value Objects → để domain tự validate format
 *   3. Gọi factory method của Aggregate
 *   4. Persist và trả kết quả
 *
 * - Không chứa business rule của domain (đã nằm trong Aggregate và Value Objects)
 */
@Service
@Transactional
public class RegisterCollaboratorUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterCollaboratorUseCase(UserRepository userRepository,
                                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public RegisterCollaboratorResult execute(RegisterCollaboratorCommand command) {

        // ── Step 1: Tạo Value Objects (tự validate format bên trong) ──────
        var email       = new Email(command.email());
        var fullName    = new FullName(command.fullName());
        var phoneNumber = new PhoneNumber(command.phoneNumber());

        // ── Step 2: Kiểm tra email trùng (Application rule) ───────────────
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email.value());
        }

        // ── Step 3: Hash password ─────────────────────────────────────────
        // Hash ở Application layer, Domain chỉ nhận HashedPassword
        var hashedPassword = new HashedPassword(
                passwordEncoder.encode(command.password())
        );

        // ── Step 4: Tạo Aggregate qua factory method ──────────────────────
        // Aggregate tự quyết định role = COLLABORATOR, status = PENDING
        var user = User.registerCollaborator(fullName, email, phoneNumber, hashedPassword);

        // ── Step 5: Persist ───────────────────────────────────────────────
        var savedUser = userRepository.save(user);

        // ── Step 6: Map sang Result DTO ───────────────────────────────────
        return new RegisterCollaboratorResult(
                savedUser.getId(),
                savedUser.getEmail().value(),
                savedUser.getFullName().value(),
                savedUser.getStatus().name(),
                "Đăng ký thành công! Tài khoản đang chờ Admin xét duyệt."
        );
    }
}