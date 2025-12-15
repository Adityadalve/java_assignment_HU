package com.finbankx.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "account_assignments", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"banker_id", "customer_id"})
})
@Getter
@Setter
public class AccountAssignment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "banker_id", nullable = false)
    private User banker;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
}

