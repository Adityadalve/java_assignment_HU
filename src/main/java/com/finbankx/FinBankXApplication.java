package com.finbankx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FinBankXApplication {
    public static void main(String[] args) {
        SpringApplication.run(FinBankXApplication.class, args);
    }
}




