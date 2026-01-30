package com.webknot.webtrak.leaveservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "leave_transactions", indexes = {
    @Index(name = "idx_leave_txn_user", columnList = "user_id"),
    @Index(name = "idx_leave_txn_request", columnList = "leave_request_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "leave_request_id")
    private UUID leaveRequestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private LeaveTransactionType transactionType;

    @Column(name = "days", nullable = false)
    private Double days;

    @Enumerated(EnumType.STRING)
    @Column(name = "balance_type")
    private LeaveBalanceType balanceType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public enum LeaveTransactionType {
        DEDUCTION,
        AWARD,
        MONTHLY_ADD,
        CARRY_FORWARD
    }

    public enum LeaveBalanceType {
        PRIMARY,
        SECONDARY,
        CARRY_FORWARD
    }
}
