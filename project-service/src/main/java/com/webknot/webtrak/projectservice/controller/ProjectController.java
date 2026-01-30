package com.webknot.webtrak.projectservice.controller;

import com.webknot.webtrak.projectservice.dto.ProjectCreateRequest;
import com.webknot.webtrak.projectservice.dto.ProjectResponse;
import com.webknot.webtrak.projectservice.dto.ProjectUpdateRequest;
import com.webknot.webtrak.projectservice.service.ProjectService;
import com.webknot.webtrak.projectservice.util.ApiResponse;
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
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Project management APIs")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    @Operation(summary = "Create project")
    public ResponseEntity<ApiResponse<ProjectResponse>> create(
            @Valid @RequestBody ProjectCreateRequest request,
            @AuthenticationPrincipal String principal) {
        ProjectResponse response = projectService.create(request, principal != null ? principal : "system");
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    @Operation(summary = "Bulk create projects")
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> createBulk(
            @Valid @RequestBody List<ProjectCreateRequest> requests,
            @AuthenticationPrincipal String principal) {
        List<ProjectResponse> responses = projectService.createBulk(requests, principal != null ? principal : "system");
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(responses));
    }

    @GetMapping("/code/{projectCode}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get project by code")
    public ResponseEntity<ApiResponse<ProjectResponse>> getByCode(@PathVariable String projectCode) {
        ProjectResponse response = projectService.getByProjectCode(projectCode);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get project by ID")
    public ResponseEntity<ApiResponse<ProjectResponse>> getById(@PathVariable UUID id) {
        ProjectResponse response = projectService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    @Operation(summary = "Update project")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectUpdateRequest request,
            @AuthenticationPrincipal String principal) {
        ProjectResponse response = projectService.update(id, request, principal != null ? principal : "system");
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @PreAuthorize("hasRole('HR') or hasRole('ADMIN')")
    @Operation(summary = "List all projects (HR)")
    public ResponseEntity<ApiResponse<Page<ProjectResponse>>> listAll(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<ProjectResponse> page = projectService.listAll(search, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/manager/{managerUserId}")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "List projects by manager")
    public ResponseEntity<ApiResponse<Page<ProjectResponse>>> listByManager(
            @PathVariable String managerUserId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ProjectResponse> page = projectService.listByManager(managerUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/employee/{employeeUserId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List projects by employee")
    public ResponseEntity<ApiResponse<Page<ProjectResponse>>> listByEmployee(
            @PathVariable String employeeUserId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ProjectResponse> page = projectService.listByEmployee(employeeUserId, pageable);
        return ResponseEntity.ok(ApiResponse.success(page));
    }
}
