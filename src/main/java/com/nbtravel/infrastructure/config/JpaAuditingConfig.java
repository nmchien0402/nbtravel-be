package com.nbtravel.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAwareImpl")  // ✅ trỏ đúng bean name
public class JpaAuditingConfig {
}
