package com.finbankx.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserImportResult {
    private int totalRows;
    private int successfulRows;
    private int failedRows;
    @Builder.Default
    private List<RowResult> results = new ArrayList<>();
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RowResult {
        private int lineNumber;
        private String email;
        private boolean success;
        private String reason; // Error message if failed, or "User created" / "User already exists" if successful
        private Long userId; // ID of created or existing user
    }
}

