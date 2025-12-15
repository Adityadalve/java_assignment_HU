package com.finbankx.repository;

import com.finbankx.model.Transfer;
import com.finbankx.model.TransferVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferVersionRepository extends JpaRepository<TransferVersion, Long> {
    List<TransferVersion> findByTransferOrderByVersionNumberDesc(Transfer transfer);
}

