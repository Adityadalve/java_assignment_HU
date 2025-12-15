package com.finbankx.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfer_versions")
@Getter
@Setter
public class TransferVersion extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_id", nullable = false)
    private Transfer transfer;

    @Column(nullable = false)
    private Integer versionNumber;

    @Column(nullable = false, scale = 2, precision = 18)
    private BigDecimal amount;

    @Column(nullable = false)
    private String currency;

    @Column(nullable = false)
    private Long destinationAccountId;

    private Long actorUserId;

    private LocalDateTime createdAt;
}

