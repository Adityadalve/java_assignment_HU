package com.finbankx.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransferActionRequest {
    @NotNull
    private Long transferId;
    private String reason;
}

