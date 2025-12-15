package com.finbankx.dto;

import com.finbankx.model.AccountStatus;
import com.finbankx.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountRequest {
    @NotBlank
    private String accountNo;
    @NotNull
    private AccountType type;
    @NotNull
    private AccountStatus status;
    @NotBlank
    private String currency;
    @NotNull
    private Long customerId;
    // Optional initial balance - can be set by any user during account creation
    private BigDecimal initialBalance;
}

