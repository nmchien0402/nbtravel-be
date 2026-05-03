package com.nbtravel.infrastructure.persistence.audit;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AuditorAwareImpl implements AuditorAware<UUID> {

    @Override
    public Optional<UUID> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Chưa login (public endpoint) → trả về empty, createdBy sẽ là NULL
        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }

        // Principal của bạn phải chứa UUID — tuỳ implementation
        // Ví dụ nếu principal là UserEntity:
        // return Optional.of(((UserEntity) auth.getPrincipal()).getId());

        return Optional.of(UUID.fromString(auth.getName()));
    }

}
