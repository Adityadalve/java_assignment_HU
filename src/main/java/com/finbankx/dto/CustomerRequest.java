package com.finbankx.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CustomerRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String email;
    private String phone;
    private String address;
    private String kycId;
}

