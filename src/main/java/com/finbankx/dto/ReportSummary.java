package com.finbankx.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportSummary {
    private LocalDate date;
    private Long totalUsers;
    private Long totalCustomers;
    private Long totalAccounts;
    private Long totalTransfers;
    private Map<String, Long> accountsByType;
    private Map<String, Long> accountsByStatus;
    private Map<String, Long> transfersByStatus;
}

