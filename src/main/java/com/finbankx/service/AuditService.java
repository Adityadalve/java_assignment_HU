package com.finbankx.service;

import com.finbankx.model.AuditEntry;
import com.finbankx.repository.AuditEntryRepository;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditService {

    private final AuditEntryRepository auditEntryRepository;

    public AuditService(AuditEntryRepository auditEntryRepository) {
        this.auditEntryRepository = auditEntryRepository;
    }

    public void record(Long actorId, String action, String entityType, Long entityId, String redactedPayload) {
        AuditEntry entry = new AuditEntry();
        entry.setActorId(actorId);
        entry.setAction(action);
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setTimestamp(LocalDateTime.now());
        entry.setCorrelationId(MDC.get("correlationId"));
        entry.setRedactedPayload(redactedPayload);
        auditEntryRepository.save(entry);
    }
}

