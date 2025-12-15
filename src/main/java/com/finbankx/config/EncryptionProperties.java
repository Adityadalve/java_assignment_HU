package com.finbankx.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "encryption")
public class EncryptionProperties {
    /**
     * Secret key for AES-GCM encryption (minimum 32 chars recommended).
     */
    private String secret = "change-this-secret-in-production-32chars";
    /**
     * Version marker to support future rotations.
     */
    private int version = 1;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }
}

