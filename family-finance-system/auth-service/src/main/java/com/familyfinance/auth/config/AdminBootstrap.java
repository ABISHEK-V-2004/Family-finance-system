package com.familyfinance.auth.config;

import com.familyfinance.auth.entity.User;
import com.familyfinance.auth.repository.UserRepository;
import com.familyfinance.common.constants.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds exactly one default ADMIN user on startup if it doesn't already
 * exist. This is the ONLY way an ADMIN account is ever created - the
 * public /api/auth/register endpoint always assigns Role.MEMBER, so the
 * system is guaranteed to have exactly one admin unless someone edits
 * the database directly.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.default.name:Admin}")
    private String adminName;

    @Value("${admin.default.email:admin@familyfinance.com}")
    private String adminEmail;

    @Value("${admin.default.password:Admin@123}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Default admin already exists ({}) - skipping bootstrap", adminEmail);
            return;
        }

        User admin = User.builder()
                .name(adminName)
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .build();

        userRepository.save(admin);
        log.info("Default admin user created -> email: {}, password: {}", adminEmail, adminPassword);
    }
}
