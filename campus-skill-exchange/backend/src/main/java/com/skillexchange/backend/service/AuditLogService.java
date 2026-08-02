package com.skillexchange.backend.service;

import com.skillexchange.backend.entity.enums.AuditAction;

public interface AuditLogService {

    void log(Long userId, AuditAction action, String details);
}
