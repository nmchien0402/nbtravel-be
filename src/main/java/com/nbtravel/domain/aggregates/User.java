package com.nbtravel.domain.aggregates;

import com.nbtravel.domain.exceptions.InvalidUserStateException;
import com.nbtravel.domain.value_objects.Email;
import com.nbtravel.domain.value_objects.FullName;
import com.nbtravel.domain.value_objects.HashedPassword;
import com.nbtravel.domain.value_objects.PhoneNumber;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class User {

    // ── Constants ─────────────────────────────────────────────────────────
    private static final int MAX_FAILED_ATTEMPTS = 5;

    // ── Enums ─────────────────────────────────────────────────────────────
    public enum Role {
        SUPER_ADMIN, ADMIN, COLLABORATOR
    }

    public enum Status {
        PENDING,    // Chờ Admin duyệt
        ACTIVE,     // Đã được duyệt, có thể đăng nhập
        LOCKED      // Bị khóa
    }

    // ── Identifiers ───────────────────────────────────────────────────────
    private final UUID id;

    // ── Value Objects ─────────────────────────────────────────────────────
    private FullName       fullName;
    private Email          email;
    private PhoneNumber    phoneNumber;
    private HashedPassword password;

    // ── Domain State ──────────────────────────────────────────────────────
    private final Role   role;
    private Status status;
    private int    failedLoginCount;

    // ── Audit ─────────────────────────────────────────────────────────────
    private Instant createdAt;
    private Instant       updatedAt;
    private UUID createdBy;
    private UUID updatedBy;

    private Instant lastLoginAt;
    private Instant lockedUntil;
    private Instant deletedAt;
    private UUID deletedBy;
    private boolean isDeleted;


    // ── Private constructor ───────────────────────────────────────────────
    public User(UUID id,
                 FullName fullName,
                 Email email,
                 PhoneNumber phoneNumber,
                 HashedPassword password,
                 Role role,
                 Status status,
                 int failedLoginCount,
                 Instant lockedUntil,
                 Instant lastLoginAt,
                 Instant deletedAt,
                 UUID deletedBy,
                 boolean isDeleted,
                 Instant createdAt,
                 Instant updatedAt,
                 UUID createdBy,
                 UUID updatedBy) {
        this.id               = id;
        this.fullName         = fullName;
        this.email            = email;
        this.phoneNumber      = phoneNumber;
        this.password         = password;
        this.role             = role;
        this.status           = status;
        this.failedLoginCount = failedLoginCount;
        this.lockedUntil      = lockedUntil;
        this.lastLoginAt        = lastLoginAt;
        this.deletedAt = deletedAt;
        this.deletedBy = deletedBy;
        this.isDeleted = isDeleted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    public User(UUID id,
                FullName fullName,
                Email email,
                PhoneNumber phoneNumber,
                HashedPassword password,
                Role role,
                Status status,
                int failedLoginCount,
                Instant lockedUntil,
                Instant lastLoginAt,
                Instant deletedAt,
                UUID deletedBy,
                boolean isDeleted) {
        this.id               = id;
        this.fullName         = fullName;
        this.email            = email;
        this.phoneNumber      = phoneNumber;
        this.password         = password;
        this.role             = role;
        this.status           = status;
        this.failedLoginCount = failedLoginCount;
        this.lockedUntil      = lockedUntil;
        this.lastLoginAt        = lastLoginAt;
        this.deletedAt = deletedAt;
        this.deletedBy = deletedBy;
        this.isDeleted = isDeleted;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Factory Methods
    // ─────────────────────────────────────────────────────────────────────

    /** Đăng ký CTV mới — luôn bắt đầu ở PENDING, failedLoginCount = 0 */
    public static User registerCollaborator(FullName fullName,
                                            Email email,
                                            PhoneNumber phoneNumber,
                                            HashedPassword password) {
        return new User(
                UUID.randomUUID(),
                fullName,
                email,
                phoneNumber,
                password,
                Role.COLLABORATOR,
                Status.PENDING,
                0,
                null,
                null,
                null,
                null,
                false
        );
    }

//    /** Reconstruct từ DB — dùng trong Repository implementation */
//    public static User reconstruct(UUID id,
//                                   FullName fullName,
//                                   Email email,
//                                   PhoneNumber phoneNumber,
//                                   HashedPassword password,
//                                   Role role,
//                                   Status status,
//                                   int failedLoginCount,
//                                   Instant createdAt,
//                                   Instant updatedAt) {
//        User user = new User(
//                id,
//                fullName,
//                email,
//                phoneNumber,
//                password,
//                role,
//                status,
//                failedLoginCount,
//                createdAt);
//        user.updatedAt = updatedAt;
//        return user;
//    }

    // ─────────────────────────────────────────────────────────────────────
    // Domain Behaviors — Login Attempt Tracking
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Ghi nhận một lần đăng nhập sai.
     * Nếu đạt ngưỡng MAX_FAILED_ATTEMPTS → tự động lock tài khoản.
     *
     * @return true nếu tài khoản vừa bị lock sau lần sai này
     */
    public boolean recordFailedLogin() {
        this.failedLoginCount++;
        this.updatedAt = Instant.now();

        if (this.failedLoginCount >= MAX_FAILED_ATTEMPTS) {
            this.status = Status.LOCKED;
            return true;
        }
        return false;
    }

    /**
     * Ghi nhận đăng nhập thành công → reset counter về 0
     */
    public void recordSuccessLogin() {
        this.failedLoginCount = 0;
        this.updatedAt        = Instant.now();
    }

    /** Số lần thử còn lại trước khi bị lock */
    public int remainingLoginAttempts() {
        return Math.max(0, MAX_FAILED_ATTEMPTS - this.failedLoginCount);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Domain Behaviors — Admin Actions
    // ─────────────────────────────────────────────────────────────────────

    public void approve() {
        if (this.status != Status.PENDING) {
            throw new InvalidUserStateException(
                    "Chỉ có thể duyệt tài khoản đang PENDING, hiện tại: " + this.status
            );
        }
        this.status    = Status.ACTIVE;
        this.updatedAt = Instant.now();
    }

    public void lock() {
        if (this.status == Status.LOCKED) {
            throw new InvalidUserStateException("Tài khoản đã bị khóa trước đó");
        }
        this.status           = Status.LOCKED;
        this.failedLoginCount = 0;
        this.updatedAt        = Instant.now();
    }

    public void unlock() {
        if (this.status != Status.LOCKED) {
            throw new InvalidUserStateException("Tài khoản không ở trạng thái bị khóa");
        }
        this.status           = Status.ACTIVE;
        this.failedLoginCount = 0;
        this.updatedAt        = Instant.now();
    }

    // ── Query Methods ─────────────────────────────────────────────────────
    public boolean isActive()  { return this.status == Status.ACTIVE;  }
    public boolean isPending() { return this.status == Status.PENDING; }
    public boolean isLocked()  { return this.status == Status.LOCKED;  }

}