package com.finbankx.service;

import com.finbankx.dto.ReportSummary;
import com.finbankx.model.AccountStatus;
import com.finbankx.model.AccountType;
import com.finbankx.model.TransferStatus;
import com.finbankx.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportingService {
    
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    
    public ReportingService(UserRepository userRepository,
                           CustomerRepository customerRepository,
                           AccountRepository accountRepository,
                           TransferRepository transferRepository) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }
    
    @Transactional(readOnly = true)
    public ReportSummary getSummaryByDate(LocalDate date) {
        ReportSummary summary = new ReportSummary();
        summary.setDate(date);
        
        // Counts up to the date
        summary.setTotalUsers(userRepository.count());
        summary.setTotalCustomers(customerRepository.count());
        summary.setTotalAccounts(accountRepository.count());
        summary.setTotalTransfers(transferRepository.count());
        
        // Accounts by type
        Map<String, Long> accountsByType = new HashMap<>();
        for (AccountType type : AccountType.values()) {
            accountsByType.put(type.name(), accountRepository.countByType(type));
        }
        summary.setAccountsByType(accountsByType);
        
        // Accounts by status
        Map<String, Long> accountsByStatus = new HashMap<>();
        for (AccountStatus status : AccountStatus.values()) {
            accountsByStatus.put(status.name(), accountRepository.countByStatus(status));
        }
        summary.setAccountsByStatus(accountsByStatus);
        
        // Transfers by status
        Map<String, Long> transfersByStatus = new HashMap<>();
        for (TransferStatus status : TransferStatus.values()) {
            transfersByStatus.put(status.name(), transferRepository.countByStatus(status));
        }
        summary.setTransfersByStatus(transfersByStatus);
        
        return summary;
    }
    
    @Transactional(readOnly = true)
    public List<ReportSummary> getSummariesByDateRange(LocalDate startDate, LocalDate endDate) {
        return startDate.datesUntil(endDate.plusDays(1))
                .map(this::getSummaryByDate)
                .collect(Collectors.toList());
    }
}

