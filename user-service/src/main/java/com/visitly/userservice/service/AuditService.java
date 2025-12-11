package com.visitly.userservice.service;

public interface AuditService {

    void log(String action, String email, String metadata);
}

