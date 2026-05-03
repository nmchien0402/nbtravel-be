package com.nbtravel.domain.repositories;

import com.nbtravel.domain.aggregates.User;
import com.nbtravel.domain.value_objects.Email;

import java.util.Optional;
import java.util.UUID;

/**
 * Domain Repository Interface
 * - Domain định nghĩa CONTRACT, Infrastructure implement
 */
public interface UserRepository {

    /** Lưu mới User */
    User save(User user);

    /** Cập nhật User đã tồn tại (failedLoginCount, status...) */
    User update(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(Email email);

    boolean existsByEmail(Email email);
}