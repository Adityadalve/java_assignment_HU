package com.finbankx;

import com.finbankx.config.EncryptionProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(EncryptionProperties.class)
public class FinBankXApplication {
    public static void main(String[] args) {
        SpringApplication.run(FinBankXApplication.class, args);
    }
}




