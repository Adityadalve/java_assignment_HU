package com.finbankx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequestDto {
    @NotNull
    private Long sourceAccountId;
    @NotNull
    private Long destinationAccountId;
    @Positive
    private BigDecimal amount;
    @NotBlank
    private String currency;
    private String idempotencyKey;
}

