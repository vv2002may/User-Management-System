package com.visitly.userservice.service.impl;

import com.visitly.userservice.entity.AuditLog;
import com.visitly.userservice.repository.AuditLogRepository;
import com.visitly.userservice.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public void log(String action, String email, String metadata) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setUserEmail(email);
        log.setMetadata(metadata);
        auditLogRepository.save(log);
    }
}

