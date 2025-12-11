package com.visitly.userservice.mapper;

import com.visitly.userservice.dto.UserResponse;
import com.visitly.userservice.entity.Role;
import com.visitly.userservice.entity.User;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    default UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }

        Set<String> roleNames = user.getRoles()
            .stream()
            .map(Role::getName)
            .collect(Collectors.toSet());

        return UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .roles(roleNames)
            .lastLoginAt(user.getLastLoginAt())
            .build();
    }
}

