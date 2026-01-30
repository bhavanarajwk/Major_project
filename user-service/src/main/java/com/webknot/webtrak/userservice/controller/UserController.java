package com.webknot.webtrak.userservice.controller;

import com.webknot.webtrak.userservice.dto.UserCreateRequest;
import com.webknot.webtrak.userservice.dto.UserResponse;
import com.webknot.webtrak.userservice.dto.UserUpdateRequest;
import com.webknot.webtrak.userservice.entity.UserStatus;
import com.webknot.webtrak.userservice.entity.UserType;
import com.webknot.webtrak.userservice.service.UserService;
import com.webknot.webtrak.userservice.util.ApiResponse;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User and profile management APIs")
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create user", description = "Create single user (Admin only, requires X-Admin-Password header)")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserCreateRequest request,
            @RequestHeader(value = "X-Admin-Password", required = false) String adminPassword,
            @AuthenticationPrincipal String principal) {
        UserResponse response = userService.createUser(request, adminPassword, principal != null ? principal : "system");
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @GetMapping("/email/{email}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user by email")
    public ResponseEntity<ApiResponse<UserResponse>> getByEmail(@PathVariable String email) {
        UserResponse response = userService.getByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/employee-id/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user by employee ID")
    public ResponseEntity<ApiResponse<UserResponse>> getByEmployeeId(@PathVariable String employeeId) {
        UserResponse response = userService.getByEmployeeId(employeeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable UUID id) {
        UserResponse response = userService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update own profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal String userId) {
        UserResponse response = userService.updateProfile(UUID.fromString(userId), request, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get own profile")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(@AuthenticationPrincipal String userId) {
        UserResponse response = userService.getById(UUID.fromString(userId));
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "Update user (HR/Admin)")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal String principal) {
        UserResponse response = userService.updateUserByHr(id, request, principal != null ? principal : "system");
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "List users with filters (HR only)")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> listUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UserType userType,
            @RequestParam(required = false) UserStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<UserResponse> page = userService.listUsersHr(search, userType, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }
}
