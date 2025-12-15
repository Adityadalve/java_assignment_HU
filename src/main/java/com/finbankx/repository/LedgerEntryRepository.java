package com.finbankx.repository;

import com.finbankx.model.Account;
import com.finbankx.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByAccount(Account account);
    List<LedgerEntry> findByLedgerTxnId(String ledgerTxnId);
}

