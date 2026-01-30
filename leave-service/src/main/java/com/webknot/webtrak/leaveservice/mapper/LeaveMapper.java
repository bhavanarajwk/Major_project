package com.webknot.webtrak.leaveservice.mapper;

import com.webknot.webtrak.leaveservice.dto.LeaveBalanceResponse;
import com.webknot.webtrak.leaveservice.dto.LeaveResponse;
import com.webknot.webtrak.leaveservice.entity.LeaveBalance;
import com.webknot.webtrak.leaveservice.entity.LeaveRequest;
import com.webknot.webtrak.leaveservice.util.LeaveDateUtil;
import org.springframework.stereotype.Component;

@Component
public class LeaveMapper {

    public LeaveResponse toResponse(LeaveRequest r) {
        if (r == null) return null;
        double daysCount = LeaveDateUtil.countLeaveDays(r.getFromDate(), r.getToDate(), Boolean.TRUE.equals(r.getHalfDay()));
        return LeaveResponse.builder()
                .id(r.getId())
                .userId(r.getUserId())
                .leaveType(r.getLeaveType())
                .fromDate(r.getFromDate())
                .toDate(r.getToDate())
                .halfDay(r.getHalfDay())
                .comments(r.getComments())
                .referenceFileUrl(r.getReferenceFileUrl())
                .status(r.getStatus())
                .hrApprovedBy(r.getHrApprovedBy())
                .hrApprovedAt(r.getHrApprovedAt())
                .hrRejectionMessage(r.getHrRejectionMessage())
                .daysCount(daysCount)
                .createdAt(r.getCreatedAt())
                .createdBy(r.getCreatedBy())
                .updatedAt(r.getUpdatedAt())
                .updatedBy(r.getUpdatedBy())
                .build();
    }

    public LeaveBalanceResponse toBalanceResponse(LeaveBalance b) {
        if (b == null) return null;
        double total = (b.getPrimaryBalance() != null ? b.getPrimaryBalance() : 0)
                + (b.getSecondaryBalance() != null ? b.getSecondaryBalance() : 0)
                + (b.getCarryForward() != null ? b.getCarryForward() : 0);
        return LeaveBalanceResponse.builder()
                .userId(b.getUserId())
                .year(b.getYear())
                .primaryBalance(b.getPrimaryBalance())
                .secondaryBalance(b.getSecondaryBalance())
                .carryForward(b.getCarryForward())
                .totalBalance(total)
                .build();
    }
}
