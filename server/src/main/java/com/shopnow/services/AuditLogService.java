package com.shopnow.service;

import com.shopnow.entity.AuditLog;
import com.shopnow.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void logAction(Long userId, String action, String entityType, Long entityId,
            String changes, String ipAddress, String status) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setChanges(changes);
        auditLog.setIpAddress(ipAddress);
        auditLog.setStatus(status);

        auditLogRepository.save(auditLog);
        log.debug("Audit log created: {} - {} for entity {} ({})", action, entityType, entityType, entityId);
    }

    public Page<AuditLog> findByUserId(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable);
    }

    public Page<AuditLog> findByEntityType(String entityType, Pageable pageable) {
        return auditLogRepository.findByEntityType(entityType, pageable);
    }

    public Page<AuditLog> findByUserIdAndEntityType(Long userId, String entityType, Pageable pageable) {
        return auditLogRepository.findByUserIdAndEntityType(userId, entityType, pageable);
    }
}
