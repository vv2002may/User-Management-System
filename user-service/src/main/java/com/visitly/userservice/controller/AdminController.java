package com.visitly.userservice.controller;

import com.visitly.userservice.dto.AdminStatsResponse;
import com.visitly.userservice.entity.User;
import com.visitly.userservice.repository.UserRepository;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminStatsResponse> stats() {
        long totalUsers = userRepository.count();
        Map<String, java.time.Instant> lastLogin = userRepository.findAll().stream()
            .collect(Collectors.toMap(User::getEmail, User::getLastLoginAt));
        AdminStatsResponse response = AdminStatsResponse.builder()
            .totalUsers(totalUsers)
            .lastLoginByUser(lastLogin)
            .build();
        return ResponseEntity.ok(response);
    }
}

