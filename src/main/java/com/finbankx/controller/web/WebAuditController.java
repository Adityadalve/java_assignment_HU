package com.finbankx.controller.web;

import com.finbankx.model.AuditEntry;
import com.finbankx.repository.AuditEntryRepository;
import com.finbankx.repository.spec.AuditSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/web/audit")
@PreAuthorize("hasAnyRole('ADMIN','OPS')")
public class WebAuditController {
    
    private final AuditEntryRepository auditEntryRepository;
    
    public WebAuditController(AuditEntryRepository auditEntryRepository) {
        this.auditEntryRepository = auditEntryRepository;
    }
    
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long actorId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Model model) {
        
        Specification<AuditEntry> spec = AuditSpecification.withFilters(actorId, action, entityType, startDate, endDate);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
        Page<AuditEntry> auditPage = auditEntryRepository.findAll(spec, pageable);
        
        model.addAttribute("auditEntries", auditPage);
        model.addAttribute("actorId", actorId);
        model.addAttribute("action", action);
        model.addAttribute("entityType", entityType);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        
        return "audit/list";
    }
}

