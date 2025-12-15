package com.finbankx.controller;

import com.finbankx.model.AuditEntry;
import com.finbankx.repository.AuditEntryRepository;
import com.finbankx.repository.spec.AuditSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditEntryRepository auditEntryRepository;

    public AuditController(AuditEntryRepository auditEntryRepository) {
        this.auditEntryRepository = auditEntryRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    public ResponseEntity<Page<AuditEntry>> list(
            Pageable pageable,
            @RequestParam(required = false) Long actorId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        Specification<AuditEntry> spec = AuditSpecification.withFilters(actorId, action, entityType, startDate, endDate);
        
        // Default sort by timestamp desc if not specified
        if (pageable.getSort().isUnsorted()) {
            pageable = org.springframework.data.domain.PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "timestamp")
            );
        }
        
        Page<AuditEntry> page = auditEntryRepository.findAll(spec, pageable);
        return ResponseEntity.ok(page);
    }
}

