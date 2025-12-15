package com.finbankx.config;

import com.finbankx.util.EncryptionUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EncryptionConfig {

    private final EncryptionProperties encryptionProperties;

    public EncryptionConfig(EncryptionProperties encryptionProperties) {
        this.encryptionProperties = encryptionProperties;
    }

    @PostConstruct
    public void initEncryption() {
        EncryptionUtil.initialize(encryptionProperties.getSecret(), encryptionProperties.getVersion());
    }
    
    public int getVersion() {
        return encryptionProperties.getVersion();
    }
    
    public void setVersion(int version) {
        encryptionProperties.setVersion(version);
    }
}

