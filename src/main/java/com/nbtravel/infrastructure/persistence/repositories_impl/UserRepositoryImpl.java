package com.nbtravel.infrastructure.persistence.repositories_impl;

import com.nbtravel.domain.aggregates.User;
import com.nbtravel.domain.repositories.UserRepository;
import com.nbtravel.domain.value_objects.Email;
import com.nbtravel.infrastructure.persistence.entities.UserEntity;
import com.nbtravel.infrastructure.persistence.mappers.UserMapper;
import com.nbtravel.infrastructure.persistence.repositories.UserJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;

    private final UserJpaRepository jpaRepository;

    public UserRepositoryImpl(UserMapper userMapper, UserJpaRepository jpaRepository) {
        this.userMapper = userMapper;
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        var entity = userMapper.toEntity(user);
        UserEntity saved = jpaRepository.save(entity);

        return userMapper.toDomain(saved);
    }

    /**
     * Update dùng save() vì JPA merge theo @Id:
     * - Nếu entity đã tồn tại trong DB → UPDATE
     * - Nếu chưa tồn tại → INSERT (nhưng ta chỉ gọi update() khi đã có)
     */
    @Override
    public User update(User user) {
        var entity = userMapper.toEntity(user);
        UserEntity saved = jpaRepository.save(entity);

        return userMapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id).map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.value()).map(userMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }
}
