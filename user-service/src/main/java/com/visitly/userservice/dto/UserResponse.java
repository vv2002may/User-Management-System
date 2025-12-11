package com.visitly.userservice.dto;

import java.time.Instant;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private Set<String> roles;
    private Instant lastLoginAt;
}

