package com.ecommerce.config;

import com.ecommerce.model.Role;
import com.ecommerce.model.User;
import com.ecommerce.repository.RoleRepository;
import com.ecommerce.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final Logger log =
            LoggerFactory.getLogger(DataInitializer.class);

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Bean
    CommandLineRunner initializeRolesAndAdmin(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            createRoleIfMissing(roleRepository, "ROLE_USER");
            createRoleIfMissing(roleRepository, "ROLE_ADMIN");

            if (adminEmail.isBlank() || adminPassword.isBlank()) {
                throw new IllegalStateException(
                        "ADMIN_EMAIL and ADMIN_PASSWORD must be configured");
            }

            if (userRepository.findByEmailIgnoreCase(adminEmail.trim()).isPresent()) {
                log.info("An account already exists for the configured admin email. No account was modified.");
                return;
            }

            Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN")
                    .orElseThrow(() ->
                            new IllegalStateException("ROLE_ADMIN not found"));

            User admin = new User();
            admin.setFirstName("Store");
            admin.setLastName("Admin");
            admin.setEmail(adminEmail.trim().toLowerCase());
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setEnabled(true);
            admin.getRoles().add(adminRole);

            userRepository.save(admin);

            log.info("Initial admin account created successfully.");
        };
    }

    private void createRoleIfMissing(
            RoleRepository roleRepository, String roleName) {

        if (roleRepository.findByRoleName(roleName).isEmpty()) {
            Role role = new Role();
            role.setRoleName(roleName);
            roleRepository.save(role);
        }
    }
}
