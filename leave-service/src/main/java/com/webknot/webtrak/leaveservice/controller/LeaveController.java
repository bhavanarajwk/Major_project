package com.webknot.webtrak.leaveservice.controller;

import com.webknot.webtrak.leaveservice.dto.*;
import com.webknot.webtrak.leaveservice.entity.LeaveType;
import com.webknot.webtrak.leaveservice.service.LeaveService;
import com.webknot.webtrak.leaveservice.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leaves")
@RequiredArgsConstructor
@Tag(name = "Leave", description = "Leave application and approval APIs")
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Apply for leave")
    public ResponseEntity<ApiResponse<LeaveResponse>> apply(
            @Valid @RequestBody LeaveApplyRequest request,
            @AuthenticationPrincipal String userId) {
        LeaveResponse response = leaveService.applyLeave(UUID.fromString(userId), request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update own pending leave")
    public ResponseEntity<ApiResponse<LeaveResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody LeaveUpdateRequest request,
            @AuthenticationPrincipal String userId) {
        LeaveResponse response = leaveService.updateLeave(id, UUID.fromString(userId), request, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get leave by ID")
    public ResponseEntity<ApiResponse<LeaveResponse>> getById(@PathVariable UUID id) {
        LeaveResponse response = leaveService.getLeave(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my leaves")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getMyLeaves(
            @AuthenticationPrincipal String userId,
            @PageableDefault(size = 20, sort = "fromDate", direction = Sort.Direction.DESC) Pageable pageable) {
        List<LeaveResponse> list = leaveService.getMyLeaves(UUID.fromString(userId), pageable);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @PostMapping("/{id}/manager-approve")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "Manager approve/reject (per project)")
    public ResponseEntity<ApiResponse<LeaveResponse>> managerApprove(
            @PathVariable UUID id,
            @RequestParam UUID projectId,
            @Valid @RequestBody LeaveApprovalRequest request,
            @AuthenticationPrincipal String managerUserId) {
        LeaveResponse response = leaveService.managerApprove(id, projectId, UUID.fromString(managerUserId), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/hr-approve")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "HR final approve/reject")
    public ResponseEntity<ApiResponse<LeaveResponse>> hrApprove(
            @PathVariable UUID id,
            @Valid @RequestBody LeaveApprovalRequest request,
            @AuthenticationPrincipal String hrUserId) {
        LeaveResponse response = leaveService.hrApprove(id, hrUserId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/balance")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my leave balance")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> getBalance(
            @AuthenticationPrincipal String userId,
            @RequestParam(defaultValue = "2025") int year) {
        LeaveBalanceResponse response = leaveService.getBalance(UUID.fromString(userId), year);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "List all leaves (HR) with filters")
    public ResponseEntity<ApiResponse<Page<LeaveResponse>>> listAll(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) LeaveType leaveType,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @PageableDefault(size = 20, sort = "fromDate", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<LeaveResponse> page = leaveService.listAllHr(userId, leaveType, year, month, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @PostMapping("/award")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Award leave to user (Admin only, e.g. for interns)")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> awardLeave(
            @RequestParam UUID userId,
            @RequestParam double days,
            @AuthenticationPrincipal String adminUserId) {
        LeaveBalanceResponse response = leaveService.awardLeave(userId, days, adminUserId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
