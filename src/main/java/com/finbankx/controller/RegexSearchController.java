package com.finbankx.controller;

import com.finbankx.model.Account;
import com.finbankx.model.LedgerEntry;
import com.finbankx.repository.AccountRepository;
import com.finbankx.repository.LedgerEntryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@RestController
@RequestMapping("/api/search")
public class RegexSearchController {

    private static final int MAX_PATTERN_LENGTH = 128;
    private static final int MAX_RESULTS = 1000;
    
    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    
    public RegexSearchController(AccountRepository accountRepository,
                                LedgerEntryRepository ledgerEntryRepository) {
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @GetMapping("/regex")
    @PreAuthorize("hasAnyRole('ADMIN','OPS')")
    public ResponseEntity<List<String>> regexSearch(
            @RequestParam String pattern,
            @RequestParam(required = false) String scope) {
        
        // Validate pattern length
        if (pattern.length() > MAX_PATTERN_LENGTH) {
            throw new IllegalArgumentException("Pattern exceeds maximum length of " + MAX_PATTERN_LENGTH + " characters");
        }
        
        // Validate regex syntax
        Pattern compiledPattern;
        try {
            compiledPattern = Pattern.compile(pattern);
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("Invalid regex pattern: " + e.getMessage());
        }
        
        // Prevent catastrophic backtracking - simple check for nested quantifiers
        if (hasCatastrophicBacktracking(pattern)) {
            throw new IllegalArgumentException("Pattern may cause catastrophic backtracking");
        }
        
        List<String> results = new ArrayList<>();
        
        // Search accounts
        if (scope == null || scope.equals("accounts") || scope.equals("all")) {
            List<Account> accounts = accountRepository.findAll();
            for (Account account : accounts) {
                if (account.getPath() != null && compiledPattern.matcher(account.getPath()).matches()) {
                    results.add("Account: " + account.getAccountNo() + " - " + account.getPath());
                    if (results.size() >= MAX_RESULTS) break;
                }
            }
        }
        
        // Search ledger entries
        if (scope == null || scope.equals("ledger") || scope.equals("all")) {
            List<LedgerEntry> entries = ledgerEntryRepository.findAll();
            for (LedgerEntry entry : entries) {
                if (entry.getPath() != null && compiledPattern.matcher(entry.getPath()).matches()) {
                    results.add("Ledger: " + entry.getLedgerTxnId() + " - " + entry.getPath());
                    if (results.size() >= MAX_RESULTS) break;
                }
            }
        }
        
        return ResponseEntity.ok(results);
    }
    
    private boolean hasCatastrophicBacktracking(String pattern) {
        // Simple heuristic: check for nested quantifiers like (.*)* or (a+)+
        // This is a basic check; for production, use a more sophisticated validator
        return pattern.matches(".*(\\(.*\\+.*\\)\\+|.*\\(.*\\*.*\\)\\*).*");
    }
}

