package com.autotransact.service;

import com.autotransact.domain.AuditLog;
import com.autotransact.domain.AuditResult;
import com.autotransact.repository.AuditLogRepository;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String eventType, String entityType, String entityId, String description, AuditResult result) {
        AuditLog log = new AuditLog();
        log.setEventTime(OffsetDateTime.now());
        log.setEventType(eventType);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDescription(description);
        log.setResult(result);
        auditLogRepository.save(log);
    }
}
