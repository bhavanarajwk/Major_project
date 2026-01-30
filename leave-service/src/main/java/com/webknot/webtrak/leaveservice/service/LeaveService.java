package com.webknot.webtrak.leaveservice.service;

import com.webknot.webtrak.leaveservice.dto.*;
import com.webknot.webtrak.leaveservice.entity.LeaveType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface LeaveService {

    LeaveResponse applyLeave(UUID userId, LeaveApplyRequest request, String createdBy);

    LeaveResponse updateLeave(UUID leaveId, UUID userId, LeaveUpdateRequest request, String updatedBy);

    LeaveResponse getLeave(UUID leaveId);

    List<LeaveResponse> getMyLeaves(UUID userId, Pageable pageable);

    LeaveResponse managerApprove(UUID leaveId, UUID projectId, UUID managerUserId, LeaveApprovalRequest request);

    LeaveResponse hrApprove(UUID leaveId, String hrUserId, LeaveApprovalRequest request);

    LeaveBalanceResponse getBalance(UUID userId, int year);

    Page<LeaveResponse> listAllHr(UUID userId, LeaveType leaveType, Integer year, Integer month, Pageable pageable);

    void runMonthlyLeaveAddition();

    void runAutoApproveManagerPending();

    LeaveBalanceResponse awardLeave(UUID userId, double days, String adminUserId);
}
