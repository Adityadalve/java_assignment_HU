package com.finbankx.controller;

import com.finbankx.dto.ReportSummary;
import com.finbankx.service.ReportingService;
import com.finbankx.util.ExportUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportingController {
    
    private final ReportingService reportingService;
    
    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }
    
    @GetMapping("/summary")
    public ResponseEntity<ReportSummary> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        return ResponseEntity.ok(reportingService.getSummaryByDate(date));
    }
    
    @GetMapping("/summary/range")
    public ResponseEntity<List<ReportSummary>> getSummaryRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportingService.getSummariesByDateRange(startDate, endDate));
    }
    
    @GetMapping(value = "/summary/export/csv", produces = "text/csv")
    public void exportSummaryCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletResponse response) throws Exception {
        if (date == null) {
            date = LocalDate.now();
        }
        
        ReportSummary summary = reportingService.getSummaryByDate(date);
        String filename = "report-summary-" + date + ".csv";
        
        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        
        ExportUtil.exportReportSummaryToCsv(summary, response.getWriter());
    }
    
    @GetMapping(value = "/summary/export/xlsx", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public void exportSummaryXlsx(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletResponse response) throws Exception {
        if (date == null) {
            date = LocalDate.now();
        }
        
        ReportSummary summary = reportingService.getSummaryByDate(date);
        String filename = "report-summary-" + date + ".xlsx";
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        
        ExportUtil.exportReportSummaryToXlsx(summary, response.getOutputStream());
    }
}

