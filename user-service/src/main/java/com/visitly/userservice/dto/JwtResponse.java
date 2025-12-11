package com.visitly.userservice.dto;

import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JwtResponse {

    private String token;
    private String tokenType;
    private String email;
    private Set<String> roles;
}

