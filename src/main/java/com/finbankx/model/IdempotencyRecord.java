package com.finbankx.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "idempotency_records")
@Getter
@Setter
public class IdempotencyRecord extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String keyValue;

    @Column(nullable = false)
    private String requestHash;

    @Column(nullable = false)
    private String responseSummary;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "transfer_id")
    private Long transferId;
}

