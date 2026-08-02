package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.entity.AuditLog;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.enums.AuditAction;
import com.skillexchange.backend.repository.AuditLogRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void log(Long userId, AuditAction action, String details) {
        try {
            User user = userId != null ? userRepository.getReferenceById(userId) : null;
            AuditLog auditLog = AuditLog.builder()
                    .user(user)
                    .action(action)
                    .details(details)
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception ex) {
            // Auditing must never break the primary business flow.
            log.warn("Failed to write audit log for action {}: {}", action, ex.getMessage());
        }
    }
}
