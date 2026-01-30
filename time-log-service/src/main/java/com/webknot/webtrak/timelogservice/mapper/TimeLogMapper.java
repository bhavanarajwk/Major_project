package com.webknot.webtrak.timelogservice.mapper;

import com.webknot.webtrak.timelogservice.dto.TimeLogResponse;
import com.webknot.webtrak.timelogservice.entity.TimeLog;
import org.springframework.stereotype.Component;

@Component
public class TimeLogMapper {

    public TimeLogResponse toResponse(TimeLog t) {
        if (t == null) return null;
        return TimeLogResponse.builder()
                .id(t.getId())
                .userId(t.getUserId())
                .projectId(t.getProjectId())
                .projectCode(t.getProjectCode())
                .logDate(t.getLogDate())
                .hours(t.getHours())
                .description(t.getDescription())
                .status(t.getStatus())
                .approvedBy(t.getApprovedBy())
                .approvedAt(t.getApprovedAt())
                .rejectionMessage(t.getRejectionMessage())
                .createdAt(t.getCreatedAt())
                .createdBy(t.getCreatedBy())
                .updatedAt(t.getUpdatedAt())
                .updatedBy(t.getUpdatedBy())
                .build();
    }
}
