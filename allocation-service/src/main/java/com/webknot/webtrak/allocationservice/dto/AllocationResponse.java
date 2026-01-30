package com.webknot.webtrak.allocationservice.dto;

import com.webknot.webtrak.allocationservice.entity.AllocationType;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllocationResponse {

    private UUID id;
    private UUID userId;
    private UUID projectId;
    private String projectCode;
    private AllocationType allocationType;
    private Double hoursPerDay;
    private String roleName;
    private Boolean isManager;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate lockedInDate;
    private Boolean active;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
}
