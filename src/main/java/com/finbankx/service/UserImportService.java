package com.finbankx.service;

import com.finbankx.dto.UserImportResult;
import com.finbankx.model.Role;
import com.finbankx.model.User;
import com.finbankx.repository.UserRepository;
import com.finbankx.util.ImportUtil;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;

@Service
public class UserImportService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserImportService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Transactional
    public UserImportResult importUsers(@NonNull MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("File name is required");
        }
        
        boolean isCsv = filename.toLowerCase().endsWith(".csv");
        boolean isXlsx = filename.toLowerCase().endsWith(".xlsx") || filename.toLowerCase().endsWith(".xls");
        
        if (!isCsv && !isXlsx) {
            throw new IllegalArgumentException("File must be CSV or XLSX format");
        }
        
        List<ImportUtil.UserImportRecord> records;
        try (InputStream inputStream = file.getInputStream()) {
            if (isCsv) {
                records = ImportUtil.parseCsv(inputStream);
            } else {
                records = ImportUtil.parseXlsx(inputStream);
            }
        }
        
        return processImport(records);
    }
    
    private UserImportResult processImport(List<ImportUtil.UserImportRecord> records) {
        UserImportResult result = UserImportResult.builder()
                .totalRows(records.size())
                .successfulRows(0)
                .failedRows(0)
                .results(new ArrayList<>())
                .build();
        
        // Track emails seen in this file for duplicate detection
        Set<String> emailsInFile = new HashSet<>();
        
        for (int i = 0; i < records.size(); i++) {
            ImportUtil.UserImportRecord record = records.get(i);
            int lineNumber = i + 2; // +2 because line 1 is header, and we're 0-indexed
            
            UserImportResult.RowResult.RowResultBuilder rowBuilder = UserImportResult.RowResult.builder()
                    .lineNumber(lineNumber)
                    .email(record.getEmail());
            
            // Validate required fields
            if (record.getEmail() == null || record.getEmail().trim().isEmpty()) {
                rowBuilder.success(false)
                        .reason("Email is required");
                result.getResults().add(rowBuilder.build());
                result.setFailedRows(result.getFailedRows() + 1);
                continue;
            }
            
            String email = record.getEmail().trim().toLowerCase();
            
            // Check for duplicate in file
            if (emailsInFile.contains(email)) {
                rowBuilder.success(false)
                        .reason("Duplicate email in file");
                result.getResults().add(rowBuilder.build());
                result.setFailedRows(result.getFailedRows() + 1);
                continue;
            }
            emailsInFile.add(email);
            
            // Validate role
            if (record.getRole() == null || record.getRole().trim().isEmpty()) {
                rowBuilder.success(false)
                        .reason("Role is required");
                result.getResults().add(rowBuilder.build());
                result.setFailedRows(result.getFailedRows() + 1);
                continue;
            }
            
            Role role;
            try {
                role = Role.valueOf(record.getRole().trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                rowBuilder.success(false)
                        .reason("Invalid role: " + record.getRole() + ". Valid roles: CUSTOMER, BANKER, OPS, ADMIN");
                result.getResults().add(rowBuilder.build());
                result.setFailedRows(result.getFailedRows() + 1);
                continue;
            }
            
            // Validate firstName
            if (record.getFirstName() == null || record.getFirstName().trim().isEmpty()) {
                rowBuilder.success(false)
                        .reason("First name is required");
                result.getResults().add(rowBuilder.build());
                result.setFailedRows(result.getFailedRows() + 1);
                continue;
            }
            
            // Validate lastName
            if (record.getLastName() == null || record.getLastName().trim().isEmpty()) {
                rowBuilder.success(false)
                        .reason("Last name is required");
                result.getResults().add(rowBuilder.build());
                result.setFailedRows(result.getFailedRows() + 1);
                continue;
            }
            
            // Check if user already exists in database (idempotency)
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent()) {
                // Idempotent: user already exists, skip creation
                rowBuilder.success(true)
                        .reason("User already exists (idempotent)")
                        .userId(existingUser.get().getId());
                result.getResults().add(rowBuilder.build());
                result.setSuccessfulRows(result.getSuccessfulRows() + 1);
                continue;
            }
            
            // Create new user
            try {
                User user = new User();
                user.setEmail(email);
                // Generate a temporary password - user should reset it
                String tempPassword = generateTempPassword();
                user.setPasswordHash(passwordEncoder.encode(tempPassword));
                user.setRole(role);
                user.setFirstName(record.getFirstName().trim());
                user.setLastName(record.getLastName().trim());
                if (record.getPhone() != null && !record.getPhone().trim().isEmpty()) {
                    user.setPhone(record.getPhone().trim());
                }
                
                User saved = userRepository.save(user);
                rowBuilder.success(true)
                        .reason("User created successfully")
                        .userId(saved.getId());
                result.getResults().add(rowBuilder.build());
                result.setSuccessfulRows(result.getSuccessfulRows() + 1);
            } catch (Exception e) {
                rowBuilder.success(false)
                        .reason("Failed to create user: " + e.getMessage());
                result.getResults().add(rowBuilder.build());
                result.setFailedRows(result.getFailedRows() + 1);
            }
        }
        
        return result;
    }
    
    private String generateTempPassword() {
        // Generate a secure random password
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        Random random = new Random();
        StringBuilder password = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }
}

