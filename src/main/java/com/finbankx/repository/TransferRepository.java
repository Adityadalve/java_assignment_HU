package com.finbankx.repository;

import com.finbankx.model.Account;
import com.finbankx.model.Transfer;
import com.finbankx.model.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long> {
    List<Transfer> findBySourceAccountOrDestinationAccount(Account source, Account dest);
    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);
    List<Transfer> findByStatus(TransferStatus status);
    long countByStatus(TransferStatus status);
}

