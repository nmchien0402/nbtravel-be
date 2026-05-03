package com.nbtravel.infrastructure.persistence.repositories;

import com.nbtravel.infrastructure.persistence.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA Repository
 * - Chỉ nằm ở Infrastructure layer
 * - Domain KHÔNG biết interface này tồn tại
 */
public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);
}
