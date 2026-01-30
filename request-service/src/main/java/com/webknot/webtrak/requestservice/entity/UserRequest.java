package com.webknot.webtrak.requestservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "user_requests", indexes = {
    @Index(name = "idx_user_request_user", columnList = "user_id"),
    @Index(name = "idx_user_request_dates", columnList = "from_date, to_date"),
    @Index(name = "idx_user_request_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false)
    private RequestType requestType;

    @Column(name = "from_date", nullable = false)
    private LocalDate fromDate;

    @Column(name = "to_date", nullable = false)
    private LocalDate toDate;

    @Column(name = "half_day")
    @Builder.Default
    private Boolean halfDay = false;

    @Column(name = "comments", length = 200)
    private String comments;

    @Column(name = "reference_file_url")
    private String referenceFileUrl;

    @Column(name = "comp_off_details")
    private String compOffDetails;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private RequestStatus status = RequestStatus.PENDING_MANAGER;

    @Column(name = "hr_approved_by")
    private String hrApprovedBy;

    @Column(name = "hr_approved_at")
    private Instant hrApprovedAt;

    @Column(name = "hr_rejection_message")
    private String hrRejectionMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "deleted")
    @Builder.Default
    private Boolean deleted = false;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
