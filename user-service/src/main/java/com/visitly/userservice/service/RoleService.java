package com.visitly.userservice.service;

import com.visitly.userservice.dto.RoleRequest;
import com.visitly.userservice.entity.Role;

public interface RoleService {

    Role createRole(RoleRequest request);

    Role findByName(String name);
}

