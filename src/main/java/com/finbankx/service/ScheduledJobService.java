package com.finbankx.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Simplified scheduled jobs for Milestone 3.
 * In a full implementation these would calculate interest and generate statements.
 */
@Service
public class ScheduledJobService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledJobService.class);

    @Scheduled(cron = "0 0 2 * * *")
    public void dailyInterestAccrual() {
        log.info("Running daily interest accrual job (stub)");
        // TODO: calculate interest and post ledger entries
    }

    @Scheduled(cron = "0 0 3 1 * *")
    public void monthlyStatements() {
        log.info("Running monthly statements generation job (stub)");
        // TODO: generate CSV/XLSX statements
    }
}

