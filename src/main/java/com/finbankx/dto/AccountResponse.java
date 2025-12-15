package com.finbankx.dto;

import com.finbankx.model.AccountStatus;
import com.finbankx.model.AccountType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AccountResponse {
    private Long id;
    private String accountNo;
    private AccountType type;
    private AccountStatus status;
    private String currency;
    private BigDecimal currentBalance;
    private Long customerId;
}

