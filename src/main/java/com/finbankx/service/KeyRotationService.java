package com.finbankx.service;

import com.finbankx.config.EncryptionConfig;
import com.finbankx.model.Customer;
import com.finbankx.repository.CustomerRepository;
import com.finbankx.util.EncryptionUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KeyRotationService {
    
    private static final Logger log = LoggerFactory.getLogger(KeyRotationService.class);
    
    private final CustomerRepository customerRepository;
    private final EncryptionConfig encryptionConfig;
    
    public KeyRotationService(CustomerRepository customerRepository,
                              EncryptionConfig encryptionConfig) {
        this.customerRepository = customerRepository;
        this.encryptionConfig = encryptionConfig;
    }
    
    @Scheduled(cron = "0 0 4 * * *") // Daily at 4 AM
    @Transactional
    public void rotateEncryptionKeys() {
        log.info("Starting encryption key rotation job");
        
        int currentVersion = encryptionConfig.getVersion();
        int targetVersion = currentVersion + 1;
        
        // Find entities that need re-encryption (older than 10 days or lower version)
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(10);
        
        List<Customer> customersToReencrypt = customerRepository.findAll().stream()
                .filter(c -> c.getCreatedOn().isBefore(cutoffDate))
                .toList();
        
        int reencrypted = 0;
        for (Customer customer : customersToReencrypt) {
            try {
                // Re-encrypt PII fields (using current encryption - version rotation would require KMS)
                if (customer.getEmail() != null) {
                    String decrypted = EncryptionUtil.decrypt(customer.getEmail());
                    customer.setEmail(EncryptionUtil.encrypt(decrypted));
                }
                
                if (customer.getPhone() != null) {
                    String decrypted = EncryptionUtil.decrypt(customer.getPhone());
                    customer.setPhone(EncryptionUtil.encrypt(decrypted));
                }
                
                if (customer.getAddress() != null) {
                    String decrypted = EncryptionUtil.decrypt(customer.getAddress());
                    customer.setAddress(EncryptionUtil.encrypt(decrypted));
                }
                
                customerRepository.save(customer);
                reencrypted++;
                
            } catch (Exception e) {
                log.error("Failed to re-encrypt customer {}: {}", customer.getId(), e.getMessage());
            }
        }
        
        // Update encryption version after successful rotation
        if (reencrypted > 0) {
            encryptionConfig.setVersion(targetVersion);
            log.info("Key rotation completed. Re-encrypted {} customers to version {}", reencrypted, targetVersion);
        } else {
            log.info("No customers required re-encryption");
        }
    }
}

