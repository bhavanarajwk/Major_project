package com.webknot.webtrak.leaveservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "leave_balances", indexes = {
    @Index(name = "idx_leave_balance_user_year", columnList = "user_id, year", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "primary_balance")
    @Builder.Default
    private Double primaryBalance = 0.0;

    @Column(name = "secondary_balance")
    @Builder.Default
    private Double secondaryBalance = 0.0;

    @Column(name = "carry_forward")
    @Builder.Default
    private Double carryForward = 0.0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
