package com.finbankx.controller;

import com.finbankx.dto.UserImportResult;
import com.finbankx.service.UserImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users/import")
@Tag(name = "User Import", description = "Bulk import users from CSV/XLSX files")
public class UserImportController {
    
    private final UserImportService userImportService;
    
    public UserImportController(UserImportService userImportService) {
        this.userImportService = userImportService;
    }
    
    @PostMapping("/csv")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Import users from CSV file", description = "Bulk import users from CSV file. Returns validation report with per-row results.")
    public ResponseEntity<UserImportResult> importUsersFromCsv(@RequestParam("file") MultipartFile file) {
        try {
            UserImportResult result = userImportService.importUsers(file);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            UserImportResult errorResult = UserImportResult.builder()
                    .totalRows(0)
                    .successfulRows(0)
                    .failedRows(0)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResult);
        }
    }
    
    @PostMapping("/xlsx")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Import users from XLSX file", description = "Bulk import users from XLSX file. Returns validation report with per-row results.")
    public ResponseEntity<UserImportResult> importUsersFromXlsx(@RequestParam("file") MultipartFile file) {
        try {
            UserImportResult result = userImportService.importUsers(file);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            UserImportResult errorResult = UserImportResult.builder()
                    .totalRows(0)
                    .successfulRows(0)
                    .failedRows(0)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResult);
        }
    }
}

