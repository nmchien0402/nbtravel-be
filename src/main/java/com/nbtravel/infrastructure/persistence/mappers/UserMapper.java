package com.nbtravel.infrastructure.persistence.mappers;

import com.nbtravel.domain.aggregates.User;
import com.nbtravel.domain.value_objects.Email;
import com.nbtravel.domain.value_objects.FullName;
import com.nbtravel.domain.value_objects.HashedPassword;
import com.nbtravel.domain.value_objects.PhoneNumber;
import com.nbtravel.infrastructure.persistence.entities.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                new FullName(entity.getFullName()),
                new Email(entity.getEmail()),
                new PhoneNumber(entity.getPhoneNumber()),
                new HashedPassword(entity.getPassword()),
                entity.getRole(),
                entity.getStatus(),
                entity.getFailedLoginCount(),
                entity.getLockedUntil(),
                entity.getLastLoginAt(),
                entity.getDeletedAt(),
                entity.getDeletedBy(),
                entity.isDeleted(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedBy()
        );
    }

    public UserEntity toEntity(User domain) {
        return UserEntity
                .builder()
                .id(domain.getId())
                .fullName(domain.getFullName().value())
                .email(domain.getEmail().value())
                .phoneNumber(domain.getPhoneNumber().value())
                .password(domain.getPassword().value())
                .role(domain.getRole())
                .status(domain.getStatus())
                .failedLoginCount(domain.getFailedLoginCount())
                .lockedUntil(domain.getLockedUntil())
                .lastLoginAt(domain.getLastLoginAt())
                .build();
    }

}
