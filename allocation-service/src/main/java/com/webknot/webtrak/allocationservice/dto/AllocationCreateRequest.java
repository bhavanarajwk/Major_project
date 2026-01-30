package com.webknot.webtrak.allocationservice.dto;

import com.webknot.webtrak.allocationservice.entity.AllocationType;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllocationCreateRequest {

    @NotNull
    private UUID userId;
    @NotNull
    private UUID projectId;
    private String projectCode;
    @NotNull
    private AllocationType allocationType;
    private Double hoursPerDay = 8.0;
    private String roleName;
    private Boolean isManager = false;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    private LocalDate lockedInDate;
}
