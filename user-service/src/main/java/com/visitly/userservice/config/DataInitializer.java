package com.visitly.userservice.config;

import com.visitly.userservice.dto.RoleRequest;
import com.visitly.userservice.entity.User;
import com.visitly.userservice.repository.UserRepository;
import com.visitly.userservice.service.RoleService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleService roleService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin-email:admin@visitly.com}")
    private String adminEmail;

    @Value("${app.bootstrap.admin-password:ChangeMe123!}")
    private String adminPassword;

    @PostConstruct
    public void seed() {
        ensureRole("ADMIN");
        ensureRole("USER");
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setUsername("system-admin");
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.getRoles().add(roleService.findByName("ADMIN"));
            admin.getRoles().add(roleService.findByName("USER"));
            userRepository.save(admin);
        }
    }

    private void ensureRole(String roleName) {
        try {
            roleService.findByName(roleName);
        } catch (Exception ex) {
            RoleRequest request = new RoleRequest();
            request.setName(roleName);
            roleService.createRole(request);
        }
    }
}

