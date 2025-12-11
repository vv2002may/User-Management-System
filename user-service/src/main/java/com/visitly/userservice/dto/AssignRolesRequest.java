package com.visitly.userservice.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignRolesRequest {

    @NotEmpty
    private List<String> roles;
}

