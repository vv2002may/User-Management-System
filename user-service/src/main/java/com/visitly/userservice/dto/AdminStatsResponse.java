package com.visitly.userservice.dto;

import java.time.Instant;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminStatsResponse {

    private long totalUsers;
    private Map<String, Instant> lastLoginByUser;
}

