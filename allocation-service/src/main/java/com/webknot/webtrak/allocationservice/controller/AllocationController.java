package com.webknot.webtrak.allocationservice.controller;
//REST APIs to manage employee–project allocations will be provided
import com.webknot.webtrak.allocationservice.dto.AllocationCreateRequest;
import com.webknot.webtrak.allocationservice.dto.AllocationResponse;
import com.webknot.webtrak.allocationservice.entity.AllocationType;
import com.webknot.webtrak.allocationservice.service.AllocationService;
import com.webknot.webtrak.allocationservice.util.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController //handles REST APIs, converts everyhthing to json
@RequestMapping("/api/v1/allocations") //base url
@RequiredArgsConstructor //this.service=service(constructor)
@Tag(name = "Allocations", description = "Allocation management APIs")//used by swagger
public class AllocationController {

    private final AllocationService allocationService; //business layerrr

    @PostMapping
    @Operation(summary = "Create allocation")
    public ResponseEntity<ApiResponse<AllocationResponse>> create(
            @Valid @RequestBody AllocationCreateRequest request) {

        AllocationResponse response =
                allocationService.create(request, "system");

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get allocation by ID")
    public ResponseEntity<ApiResponse<AllocationResponse>> getById(
            @PathVariable UUID id) {

        AllocationResponse response = allocationService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "List allocations with filters")
    public ResponseEntity<ApiResponse<Page<AllocationResponse>>> listAll(
            @RequestParam(required = false) String projectCode,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) AllocationType allocationType,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<AllocationResponse> page =
                allocationService.listAll(projectCode, userId, allocationType, search, pageable);

        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "List allocations by user")
    public ResponseEntity<ApiResponse<List<AllocationResponse>>> listByUser(
            @PathVariable UUID userId) {

        List<AllocationResponse> list = allocationService.listByUser(userId);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/project/{projectId}")
    @Operation(summary = "List allocations by project")
    public ResponseEntity<ApiResponse<List<AllocationResponse>>> listByProject(
            @PathVariable UUID projectId) {

        List<AllocationResponse> list = allocationService.listByProject(projectId);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/expiring")
    @Operation(summary = "List allocations expiring in N days")
    public ResponseEntity<ApiResponse<List<AllocationResponse>>> listExpiring(
            @RequestParam(defaultValue = "30") int days) {

        LocalDate from = LocalDate.now();
        LocalDate to = from.plusDays(days);

        List<AllocationResponse> list =
                allocationService.listExpiring(from, to, days);

        return ResponseEntity.ok(ApiResponse.success(list));
    }
}
