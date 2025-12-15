package com.finbankx.repository;

import com.finbankx.model.Account;
import com.finbankx.model.Transfer;
import com.finbankx.model.TransferHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferHoldRepository extends JpaRepository<TransferHold, Long> {
    List<TransferHold> findByTransfer(Transfer transfer);
    List<TransferHold> findByAccount(Account account);
}

