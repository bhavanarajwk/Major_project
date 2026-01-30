package com.webknot.webtrak.allocationservice.mapper;

import com.webknot.webtrak.allocationservice.dto.AllocationResponse;
import com.webknot.webtrak.allocationservice.entity.Allocation;
import org.springframework.stereotype.Component;

@Component
public class AllocationMapper {

    public AllocationResponse toResponse(Allocation a) {
        if (a == null) return null;
        return AllocationResponse.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .projectId(a.getProjectId())
                .projectCode(a.getProjectCode())
                .allocationType(a.getAllocationType())
                .hoursPerDay(a.getHoursPerDay())
                .roleName(a.getRoleName())
                .isManager(a.getIsManager())
                .startDate(a.getStartDate())
                .endDate(a.getEndDate())
                .lockedInDate(a.getLockedInDate())
                .active(a.getActive())
                .createdAt(a.getCreatedAt())
                .createdBy(a.getCreatedBy())
                .updatedAt(a.getUpdatedAt())
                .updatedBy(a.getUpdatedBy())
                .build();
    }
}
