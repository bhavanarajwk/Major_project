package com.webknot.webtrak.requestservice.controller;

import com.webknot.webtrak.requestservice.dto.*;
import com.webknot.webtrak.requestservice.entity.RequestType;
import com.webknot.webtrak.requestservice.service.RequestService;
import com.webknot.webtrak.requestservice.util.ApiResponse;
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
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
@Tag(name = "Requests", description = "Leave/WFH/COMP_OFF request and approval APIs")
public class RequestController {

    private final RequestService requestService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create request (LEAVE, WFH, COMP_OFF)")
    public ResponseEntity<ApiResponse<RequestResponse>> create(
            @Valid @RequestBody RequestCreateRequest request,
            @AuthenticationPrincipal String userId) {
        RequestResponse response = requestService.create(UUID.fromString(userId), request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update own pending request")
    public ResponseEntity<ApiResponse<RequestResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody RequestUpdateRequest request,
            @AuthenticationPrincipal String userId) {
        RequestResponse response = requestService.update(id, UUID.fromString(userId), request, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete pending request (own or HR can delete any)")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal String userId) {
        requestService.delete(id, UUID.fromString(userId), false);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/hr")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "HR delete any pending request")
    public ResponseEntity<Void> deleteByHr(@PathVariable UUID id) {
        requestService.delete(id, UUID.fromString("00000000-0000-0000-0000-000000000000"), true);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get request by ID")
    public ResponseEntity<ApiResponse<RequestResponse>> getById(@PathVariable UUID id) {
        RequestResponse response = requestService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my requests with filters")
    public ResponseEntity<ApiResponse<List<RequestResponse>>> getMyRequests(
            @AuthenticationPrincipal String userId,
            @RequestParam(required = false) RequestType requestType,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @PageableDefault(size = 20, sort = "fromDate", direction = Sort.Direction.DESC) Pageable pageable) {
        List<RequestResponse> list = requestService.getMyRequests(UUID.fromString(userId), requestType, fromDate, toDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @PostMapping("/{id}/manager-approve")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "Manager approve/reject (per project)")
    public ResponseEntity<ApiResponse<RequestResponse>> managerApprove(
            @PathVariable UUID id,
            @RequestParam UUID projectId,
            @Valid @RequestBody RequestApprovalRequest request,
            @AuthenticationPrincipal String managerUserId) {
        RequestResponse response = requestService.managerApprove(id, projectId, UUID.fromString(managerUserId), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/hr-approve")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "HR final approve/reject")
    public ResponseEntity<ApiResponse<RequestResponse>> hrApprove(
            @PathVariable UUID id,
            @Valid @RequestBody RequestApprovalRequest request,
            @AuthenticationPrincipal String hrUserId) {
        RequestResponse response = requestService.hrApprove(id, hrUserId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN') or hasRole('MANAGER')")
    @Operation(summary = "List all requests with filters")
    public ResponseEntity<ApiResponse<Page<RequestResponse>>> listAll(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) RequestType requestType,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @PageableDefault(size = 20, sort = "fromDate", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<RequestResponse> page = requestService.listAll(userId, requestType, fromDate, toDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }
}
