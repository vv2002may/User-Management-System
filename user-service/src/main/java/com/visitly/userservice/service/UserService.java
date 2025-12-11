package com.visitly.userservice.service;

import com.visitly.userservice.dto.AssignRolesRequest;
import com.visitly.userservice.dto.JwtResponse;
import com.visitly.userservice.dto.UserLoginRequest;
import com.visitly.userservice.dto.UserRegistrationRequest;
import com.visitly.userservice.dto.UserResponse;

public interface UserService {

    UserResponse registerUser(UserRegistrationRequest request);

    JwtResponse login(UserLoginRequest request);

    UserResponse getCurrentUser();

    UserResponse assignRoles(Long userId, AssignRolesRequest request);
}

