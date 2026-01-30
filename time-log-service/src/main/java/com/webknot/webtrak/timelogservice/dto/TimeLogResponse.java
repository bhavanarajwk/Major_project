package com.webknot.webtrak.timelogservice.dto;

import com.webknot.webtrak.timelogservice.entity.TimeLogStatus;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeLogResponse {

    private UUID id;
    private UUID userId;
    private UUID projectId;
    private String projectCode;
    private LocalDate logDate;
    private Double hours;
    private String description;
    private TimeLogStatus status;
    private String approvedBy;
    private Instant approvedAt;
    private String rejectionMessage;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
}
