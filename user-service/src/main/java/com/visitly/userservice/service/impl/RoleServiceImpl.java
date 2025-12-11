package com.visitly.userservice.service.impl;

import com.visitly.userservice.dto.RoleRequest;
import com.visitly.userservice.entity.Role;
import com.visitly.userservice.exception.ResourceAlreadyExistsException;
import com.visitly.userservice.exception.ResourceNotFoundException;
import com.visitly.userservice.repository.RoleRepository;
import com.visitly.userservice.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public Role createRole(RoleRequest request) {
        String normalized = request.getName().toUpperCase();
        if (roleRepository.existsByName(normalized)) {
            throw new ResourceAlreadyExistsException("Role already exists");
        }
        Role role = new Role(normalized);
        return roleRepository.save(role);
    }

    @Override
    public Role findByName(String name) {
        String normalized = name.toUpperCase();
        return roleRepository.findByName(normalized)
            .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + normalized));
    }
}

