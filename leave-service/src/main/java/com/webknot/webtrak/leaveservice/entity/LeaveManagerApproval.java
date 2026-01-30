package com.webknot.webtrak.leaveservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "leave_manager_approvals", indexes = {
    @Index(name = "idx_leave_mgr_approval_request", columnList = "leave_request_id"),
    @Index(name = "idx_leave_mgr_approval_project", columnList = "project_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveManagerApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "leave_request_id", nullable = false)
    private UUID leaveRequestId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "manager_user_id", nullable = false)
    private UUID managerUserId;

    @Column(name = "approved")
    private Boolean approved;

    @Column(name = "message")
    private String message;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
