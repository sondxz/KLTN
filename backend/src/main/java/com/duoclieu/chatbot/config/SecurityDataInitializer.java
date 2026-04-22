package com.duoclieu.chatbot.config;

import com.duoclieu.chatbot.entity.Role;
import com.duoclieu.chatbot.entity.User;
import com.duoclieu.chatbot.enums.AuthProvider;
import com.duoclieu.chatbot.enums.RoleName;
import com.duoclieu.chatbot.repository.RoleRepository;
import com.duoclieu.chatbot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class SecurityDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(SecurityDataInitializer.class);

    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_EMAIL = "admin@duoclieu.vn";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    @Bean
    public CommandLineRunner seedSecurityData(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            Role userRole = ensureRole(roleRepository, RoleName.ROLE_USER);
            Role adminRole = ensureRole(roleRepository, RoleName.ROLE_ADMIN);

            userRepository.findByUsername(DEFAULT_ADMIN_USERNAME).ifPresentOrElse(existingAdmin -> {
                Set<Role> roles = new HashSet<>(Objects.requireNonNullElse(existingAdmin.getRoles(), Set.of()));
                Set<RoleName> roleNames = roles.stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet());

                boolean updated = false;
                if (!roleNames.contains(RoleName.ROLE_USER)) {
                    roles.add(userRole);
                    updated = true;
                }
                if (!roleNames.contains(RoleName.ROLE_ADMIN)) {
                    roles.add(adminRole);
                    updated = true;
                }

                if (updated) {
                    existingAdmin.setRoles(roles);
                    userRepository.save(existingAdmin);
                    log.info("Updated default admin roles for user: {}", DEFAULT_ADMIN_USERNAME);
                }
            }, () -> {
                if (Boolean.TRUE.equals(userRepository.existsByEmail(DEFAULT_ADMIN_EMAIL))) {
                    log.warn("Default admin username '{}' not found but email '{}' already exists. Skipping admin auto-create.",
                            DEFAULT_ADMIN_USERNAME, DEFAULT_ADMIN_EMAIL);
                    return;
                }

                User admin = User.builder()
                        .username(DEFAULT_ADMIN_USERNAME)
                        .email(DEFAULT_ADMIN_EMAIL)
                        .password(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD))
                        .fullName("Quan tri vien")
                        .enabled(true)
                        .provider(AuthProvider.LOCAL)
                        .roles(new HashSet<>(Set.of(userRole, adminRole)))
                        .build();

                userRepository.save(admin);
                log.info("Created default admin account: {}", DEFAULT_ADMIN_USERNAME);
            });
        };
    }

    private Role ensureRole(RoleRepository roleRepository, RoleName roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    Role role = Role.builder().name(roleName).build();
                    Role saved = roleRepository.save(role);
                    log.info("Created missing role: {}", roleName);
                    return saved;
                });
    }
}
