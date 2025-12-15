package com.finbankx.dto;

import com.finbankx.model.TransferStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransferResponse {
    private Long id;
    private Long sourceAccountId;
    private Long destinationAccountId;
    private String sourceAccountNo;
    private String destinationAccountNo;
    private BigDecimal amount;
    private String currency;
    private TransferStatus status;
    private LocalDateTime createdOn;
    private LocalDateTime authorizedAt;
    private LocalDateTime postedAt;
    private LocalDateTime cancelledAt;
    private String cancelReason;
    private String ledgerTxnId;
}

