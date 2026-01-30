package com.webknot.webtrak.leaveservice.service.impl;

import com.webknot.webtrak.leaveservice.dto.*;
import com.webknot.webtrak.leaveservice.entity.*;
import com.webknot.webtrak.leaveservice.exception.BadRequestException;
import com.webknot.webtrak.leaveservice.exception.ResourceNotFoundException;
import com.webknot.webtrak.leaveservice.mapper.LeaveMapper;
import com.webknot.webtrak.leaveservice.repository.*;
import com.webknot.webtrak.leaveservice.service.LeaveService;
import com.webknot.webtrak.leaveservice.util.LeaveDateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LeaveServiceImpl implements LeaveService {

    private static final double MAX_BORROW_DAYS = 3.0;
    private static final double MONTHLY_LEAVE_DAYS = 1.5;

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveTransactionRepository leaveTransactionRepository;
    private final LeaveManagerApprovalRepository leaveManagerApprovalRepository;
    private final LeaveMapper leaveMapper;

    @Override
    public LeaveResponse applyLeave(UUID userId, LeaveApplyRequest request, String createdBy) {
        if (request.getToDate().isBefore(request.getFromDate())) {
            throw new BadRequestException("To date must be after or equal to from date");
        }
        if (Boolean.TRUE.equals(request.getHalfDay()) && !request.getFromDate().equals(request.getToDate())) {
            throw new BadRequestException("Half-day leave allowed only for single day");
        }
        if (request.getComments() != null && request.getComments().length() > 200) {
            throw new BadRequestException("Comments cannot exceed 200 characters");
        }
        List<LeaveStatus> overlappingStatuses = List.of(LeaveStatus.PENDING_MANAGER, LeaveStatus.PENDING_HR, LeaveStatus.APPROVED, LeaveStatus.AUTO_APPROVED_MANAGER);
        List<LeaveRequest> overlapping = leaveRequestRepository.findOverlapping(userId, request.getFromDate(), request.getToDate(), overlappingStatuses);
        if (!overlapping.isEmpty()) {
            throw new BadRequestException("Another pending or approved leave exists for the same period");
        }
        double daysRequired = LeaveDateUtil.countLeaveDays(request.getFromDate(), request.getToDate(), Boolean.TRUE.equals(request.getHalfDay()));
        int year = Year.now().getValue();
        LeaveBalance balance = getOrCreateBalance(userId, year);
        double totalBalance = (balance.getPrimaryBalance() != null ? balance.getPrimaryBalance() : 0)
                + (balance.getSecondaryBalance() != null ? balance.getSecondaryBalance() : 0)
                + (balance.getCarryForward() != null ? balance.getCarryForward() : 0);
        if (totalBalance - daysRequired < -MAX_BORROW_DAYS) {
            throw new BadRequestException("Insufficient leave balance (can borrow up to -3 days)");
        }
        LeaveRequest leave = LeaveRequest.builder()
                .userId(userId)
                .leaveType(request.getLeaveType())
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .halfDay(request.getHalfDay() != null ? request.getHalfDay() : false)
                .comments(request.getComments())
                .referenceFileUrl(request.getReferenceFileUrl())
                .status(LeaveStatus.PENDING_MANAGER)
                .createdBy(createdBy)
                .deleted(false)
                .build();
        leave = leaveRequestRepository.save(leave);
        log.info("Leave applied: {} for user {}", leave.getId(), userId);
        return leaveMapper.toResponse(leave);
    }

    @Override
    public LeaveResponse updateLeave(UUID leaveId, UUID userId, LeaveUpdateRequest request, String updatedBy) {
        LeaveRequest leave = leaveRequestRepository.findByIdAndDeletedFalse(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", leaveId));
        if (!leave.getUserId().equals(userId)) {
            throw new BadRequestException("Cannot update another user's leave");
        }
        if (leave.getStatus() != LeaveStatus.PENDING_MANAGER && leave.getStatus() != LeaveStatus.PENDING_HR) {
            throw new BadRequestException("Can update only pending leave");
        }
        if (request.getFromDate() != null) leave.setFromDate(request.getFromDate());
        if (request.getToDate() != null) leave.setToDate(request.getToDate());
        if (request.getHalfDay() != null) leave.setHalfDay(request.getHalfDay());
        if (request.getComments() != null) leave.setComments(request.getComments());
        if (request.getReferenceFileUrl() != null) leave.setReferenceFileUrl(request.getReferenceFileUrl());
        if (request.getLeaveType() != null) leave.setLeaveType(request.getLeaveType());
        leave.setUpdatedBy(updatedBy);
        leave = leaveRequestRepository.save(leave);
        return leaveMapper.toResponse(leave);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveResponse getLeave(UUID leaveId) {
        LeaveRequest leave = leaveRequestRepository.findByIdAndDeletedFalse(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", leaveId));
        return leaveMapper.toResponse(leave);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getMyLeaves(UUID userId, Pageable pageable) {
        return leaveRequestRepository.findByUserIdAndDeletedFalseOrderByFromDateDesc(userId, pageable)
                .stream().map(leaveMapper::toResponse).toList();
    }

    @Override
    public LeaveResponse managerApprove(UUID leaveId, UUID projectId, UUID managerUserId, LeaveApprovalRequest request) {
        LeaveRequest leave = leaveRequestRepository.findByIdAndDeletedFalse(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", leaveId));
        if (leave.getUserId().equals(managerUserId)) {
            throw new BadRequestException("Self-approval not allowed");
        }
        if (leave.getStatus() != LeaveStatus.PENDING_MANAGER && leave.getStatus() != LeaveStatus.AUTO_APPROVED_MANAGER) {
            throw new BadRequestException("Leave is not pending manager approval");
        }
        if (!request.getApproved() && (request.getMessage() == null || request.getMessage().isBlank())) {
            throw new BadRequestException("Rejection requires a message");
        }
        LeaveManagerApproval approval = leaveManagerApprovalRepository.findByLeaveRequestIdAndProjectId(leaveId, projectId).orElse(null);
        if (approval != null) {
            throw new BadRequestException("Cannot approve/reject same request twice");
        }
        approval = LeaveManagerApproval.builder()
                .leaveRequestId(leaveId)
                .projectId(projectId)
                .managerUserId(managerUserId)
                .approved(request.getApproved())
                .message(request.getMessage())
                .build();
        leaveManagerApprovalRepository.save(approval);
        if (request.getApproved()) {
            leave.setStatus(LeaveStatus.PENDING_HR);
        } else {
            leave.setStatus(LeaveStatus.REJECTED);
        }
        leave = leaveRequestRepository.save(leave);
        return leaveMapper.toResponse(leave);
    }

    @Override
    public LeaveResponse hrApprove(UUID leaveId, String hrUserId, LeaveApprovalRequest request) {
        LeaveRequest leave = leaveRequestRepository.findByIdAndDeletedFalse(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", leaveId));
        if (leave.getStatus() == LeaveStatus.APPROVED || leave.getStatus() == LeaveStatus.REJECTED) {
            throw new BadRequestException("Leave already has final status");
        }
        if (!request.getApproved() && (request.getMessage() == null || request.getMessage().isBlank())) {
            throw new BadRequestException("Rejection requires a message");
        }
        leave.setHrApprovedBy(hrUserId);
        leave.setHrApprovedAt(Instant.now());
        leave.setHrRejectionMessage(request.getMessage());
        leave.setStatus(request.getApproved() ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        leave = leaveRequestRepository.save(leave);
        if (request.getApproved()) {
            deductBalance(leave);
        }
        return leaveMapper.toResponse(leave);
    }

    private void deductBalance(LeaveRequest leave) {
        double days = LeaveDateUtil.countLeaveDays(leave.getFromDate(), leave.getToDate(), Boolean.TRUE.equals(leave.getHalfDay()));
        int year = leave.getFromDate().getYear();
        LeaveBalance balance = getOrCreateBalance(leave.getUserId(), year);
        double remaining = days;
        if (balance.getPrimaryBalance() != null && balance.getPrimaryBalance() > 0 && remaining > 0) {
            double deduct = Math.min(balance.getPrimaryBalance(), remaining);
            balance.setPrimaryBalance(balance.getPrimaryBalance() - deduct);
            remaining -= deduct;
            leaveTransactionRepository.save(LeaveTransaction.builder()
                    .userId(leave.getUserId())
                    .leaveRequestId(leave.getId())
                    .transactionType(LeaveTransaction.LeaveTransactionType.DEDUCTION)
                    .days(-deduct)
                    .balanceType(LeaveTransaction.LeaveBalanceType.PRIMARY)
                    .build());
        }
        if (remaining > 0 && balance.getSecondaryBalance() != null && balance.getSecondaryBalance() > 0) {
            double deduct = Math.min(balance.getSecondaryBalance(), remaining);
            balance.setSecondaryBalance(balance.getSecondaryBalance() - deduct);
            leaveTransactionRepository.save(LeaveTransaction.builder()
                    .userId(leave.getUserId())
                    .leaveRequestId(leave.getId())
                    .transactionType(LeaveTransaction.LeaveTransactionType.DEDUCTION)
                    .days(-deduct)
                    .balanceType(LeaveTransaction.LeaveBalanceType.SECONDARY)
                    .build());
        }
        leaveBalanceRepository.save(balance);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveBalanceResponse getBalance(UUID userId, int year) {
        LeaveBalance balance = leaveBalanceRepository.findByUserIdAndYear(userId, year)
                .orElse(LeaveBalance.builder().userId(userId).year(year).primaryBalance(0.0).secondaryBalance(0.0).carryForward(0.0).build());
        return leaveMapper.toBalanceResponse(balance);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeaveResponse> listAllHr(UUID userId, LeaveType leaveType, Integer year, Integer month, Pageable pageable) {
        return leaveRequestRepository.findAllFiltered(userId, leaveType, year, month, pageable)
                .map(leaveMapper::toResponse);
    }

    @Override
    @Scheduled(cron = "0 0 0 1 * ?")
    public void runMonthlyLeaveAddition() {
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();
        List<LeaveBalance> all = leaveBalanceRepository.findAll().stream()
                .filter(b -> b.getYear().equals(year))
                .toList();
        for (LeaveBalance b : all) {
            if (month >= 1 && month <= 7) {
                b.setPrimaryBalance((b.getPrimaryBalance() != null ? b.getPrimaryBalance() : 0) + MONTHLY_LEAVE_DAYS);
            } else {
                b.setSecondaryBalance((b.getSecondaryBalance() != null ? b.getSecondaryBalance() : 0) + MONTHLY_LEAVE_DAYS);
            }
            leaveBalanceRepository.save(b);
            leaveTransactionRepository.save(LeaveTransaction.builder()
                    .userId(b.getUserId())
                    .transactionType(LeaveTransaction.LeaveTransactionType.MONTHLY_ADD)
                    .days(MONTHLY_LEAVE_DAYS)
                    .balanceType(month <= 7 ? LeaveTransaction.LeaveBalanceType.PRIMARY : LeaveTransaction.LeaveBalanceType.SECONDARY)
                    .build());
        }
        log.info("Monthly leave addition completed for {}", now);
    }

    @Override
    @Scheduled(cron = "0 0 12 * * ?")
    public void runAutoApproveManagerPending() {
        LocalDate today = LocalDate.now();
        List<LeaveRequest> pending = leaveRequestRepository.findByStatusAndFromDate(LeaveStatus.PENDING_MANAGER, today);
        for (LeaveRequest leave : pending) {
            leave.setStatus(LeaveStatus.AUTO_APPROVED_MANAGER);
            leaveRequestRepository.save(leave);
        }
        log.info("Auto-approved {} manager-pending leaves for start date {}", pending.size(), today);
    }

    @Override
    public LeaveBalanceResponse awardLeave(UUID userId, double days, String adminUserId) {
        int year = Year.now().getValue();
        LeaveBalance balance = getOrCreateBalance(userId, year);
        balance.setSecondaryBalance((balance.getSecondaryBalance() != null ? balance.getSecondaryBalance() : 0) + days);
        leaveBalanceRepository.save(balance);
        leaveTransactionRepository.save(LeaveTransaction.builder()
                .userId(userId)
                .transactionType(LeaveTransaction.LeaveTransactionType.AWARD)
                .days(days)
                .balanceType(LeaveTransaction.LeaveBalanceType.SECONDARY)
                .build());
        log.info("Awarded {} days to user {} by {}", days, userId, adminUserId);
        return leaveMapper.toBalanceResponse(balance);
    }

    private LeaveBalance getOrCreateBalance(UUID userId, int year) {
        return leaveBalanceRepository.findByUserIdAndYear(userId, year)
                .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                        .userId(userId)
                        .year(year)
                        .primaryBalance(0.0)
                        .secondaryBalance(0.0)
                        .carryForward(0.0)
                        .build()));
    }
}
