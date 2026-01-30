package com.webknot.webtrak.timelogservice.controller;

import com.webknot.webtrak.timelogservice.dto.*;
import com.webknot.webtrak.timelogservice.service.TimeLogService;
import com.webknot.webtrak.timelogservice.util.ApiResponse;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/time-logs")
@RequiredArgsConstructor
@Tag(name = "Time Logs", description = "Time log entry and approval APIs")
public class TimeLogController {

    private final TimeLogService timeLogService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Log time (0-3 hours per entry)")
    public ResponseEntity<ApiResponse<TimeLogResponse>> create(
            @Valid @RequestBody TimeLogCreateRequest request,
            @AuthenticationPrincipal String userId) {
        TimeLogResponse response = timeLogService.create(UUID.fromString(userId), request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update own time log (only if SUBMITTED)")
    public ResponseEntity<ApiResponse<TimeLogResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody TimeLogUpdateRequest request,
            @AuthenticationPrincipal String userId) {
        TimeLogResponse response = timeLogService.update(id, UUID.fromString(userId), request, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete own time log (only if SUBMITTED)")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal String userId) {
        timeLogService.delete(id, UUID.fromString(userId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get time log by ID")
    public ResponseEntity<ApiResponse<TimeLogResponse>> getById(@PathVariable UUID id) {
        TimeLogResponse response = timeLogService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my time logs")
    public ResponseEntity<ApiResponse<Page<TimeLogResponse>>> getMyTimeLogs(
            @AuthenticationPrincipal String userId,
            @PageableDefault(size = 20, sort = "logDate", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<TimeLogResponse> page = timeLogService.getMyTimeLogs(UUID.fromString(userId), pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "List time logs with filters (HR/Manager)")
    public ResponseEntity<ApiResponse<Page<TimeLogResponse>>> listAll(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @PageableDefault(size = 20, sort = "logDate", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<TimeLogResponse> page = timeLogService.listAll(userId, projectId, fromDate, toDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "Approve/reject single time log (project manager)")
    public ResponseEntity<ApiResponse<TimeLogResponse>> approve(
            @PathVariable UUID id,
            @Valid @RequestBody TimeLogApprovalRequest request,
            @AuthenticationPrincipal String managerUserId) {
        TimeLogResponse response = timeLogService.approve(id, managerUserId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/batch-approve")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "Approve/reject batch by user, project, date range")
    public ResponseEntity<ApiResponse<List<TimeLogResponse>>> approveBatch(
            @RequestParam(required = false) UUID userId,
            @RequestParam UUID projectId,
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate,
            @Valid @RequestBody TimeLogApprovalRequest request,
            @AuthenticationPrincipal String managerUserId) {
        List<TimeLogResponse> list = timeLogService.approveBatch(userId, projectId, fromDate, toDate, managerUserId, request);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/total-hours")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get total hours logged for a day (own)")
    public ResponseEntity<ApiResponse<Double>> getTotalHoursForDay(
            @AuthenticationPrincipal String userId,
            @RequestParam LocalDate logDate) {
        Double total = timeLogService.getTotalHoursForDay(UUID.fromString(userId), logDate);
        return ResponseEntity.ok(ApiResponse.success(total));
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "Export time logs (filter by user, project, date range)")
    public ResponseEntity<ApiResponse<TimeLogExportResponse>> export(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID projectId,
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate) {
        TimeLogExportResponse response = timeLogService.export(userId, projectId, fromDate, toDate);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
