package com.webknot.webtrak.leaveservice.dto;

import com.webknot.webtrak.leaveservice.entity.LeaveStatus;
import com.webknot.webtrak.leaveservice.entity.LeaveType;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveResponse {

    private UUID id;
    private UUID userId;
    private LeaveType leaveType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Boolean halfDay;
    private String comments;
    private String referenceFileUrl;
    private LeaveStatus status;
    private String hrApprovedBy;
    private Instant hrApprovedAt;
    private String hrRejectionMessage;
    private Double daysCount;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
}
