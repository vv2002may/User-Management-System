package com.visitly.userservice.service.impl;

import com.visitly.userservice.config.CacheConfig;
import com.visitly.userservice.dto.AssignRolesRequest;
import com.visitly.userservice.dto.JwtResponse;
import com.visitly.userservice.dto.RoleRequest;
import com.visitly.userservice.dto.UserLoginRequest;
import com.visitly.userservice.dto.UserRegistrationRequest;
import com.visitly.userservice.dto.UserResponse;
import com.visitly.userservice.entity.Role;
import com.visitly.userservice.entity.User;
import com.visitly.userservice.exception.ResourceAlreadyExistsException;
import com.visitly.userservice.exception.ResourceNotFoundException;
import com.visitly.userservice.exception.UnauthorizedException;
import com.visitly.userservice.mapper.UserMapper;
import com.visitly.userservice.messaging.UserEventProducer;
import com.visitly.userservice.repository.UserRepository;
import com.visitly.userservice.security.JwtTokenProvider;
import com.visitly.userservice.service.AuditService;
import com.visitly.userservice.service.RoleService;
import com.visitly.userservice.service.UserService;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final UserEventProducer userEventProducer;
    private final AuditService auditService;

    @Override
    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResourceAlreadyExistsException("Email already registered");
        }
        User user = new User();
        user.setEmail(normalizedEmail);
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        Role defaultRole = ensureDefaultRole();
        user.setRoles(new HashSet<>(Set.of(defaultRole)));
        User savedUser = userRepository.save(user);

        userEventProducer.publishRegistrationEvent(savedUser.getEmail());
        auditService.log("USER_REGISTERED", savedUser.getEmail(), "User created");
        return userMapper.toUserResponse(savedUser);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CURRENT_USER_CACHE, allEntries = true, beforeInvocation = true)
    public JwtResponse login(UserLoginRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(normalizedEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        Set<String> roles = user.getRoles().stream().map(Role::getName).collect(Collectors.toSet());
        String token = jwtTokenProvider.generateToken(user.getEmail(), roles);

        userEventProducer.publishLoginEvent(user.getEmail());
        auditService.log("USER_LOGGED_IN", user.getEmail(), "Successful login");

        return JwtResponse.builder()
            .token(token)
            .tokenType("Bearer")
            .email(user.getEmail())
            .roles(roles)
            .build();
    }

    @Override
    @Cacheable(value = CacheConfig.CURRENT_USER_CACHE,
        key = "T(org.springframework.security.core.context.SecurityContextHolder).getContext().authentication?.name")
    public UserResponse getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("User not authenticated");
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CURRENT_USER_CACHE, allEntries = true)
    public UserResponse assignRoles(Long userId, AssignRolesRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<Role> roles = request.getRoles().stream()
            .map(roleService::findByName)
            .toList();
        user.setRoles(new HashSet<>(roles));
        User saved = userRepository.save(user);
        auditService.log("ROLES_UPDATED", saved.getEmail(), "Roles updated to " + request.getRoles());
        return userMapper.toUserResponse(saved);
    }

    private Role ensureDefaultRole() {
        try {
            return roleService.findByName("USER");
        } catch (ResourceNotFoundException ex) {
            RoleRequest request = new RoleRequest();
            request.setName("USER");
            return roleService.createRole(request);
        }
    }
}

