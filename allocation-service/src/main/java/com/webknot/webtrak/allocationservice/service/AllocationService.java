package com.webknot.webtrak.allocationservice.service;

import com.webknot.webtrak.allocationservice.dto.AllocationCreateRequest;
import com.webknot.webtrak.allocationservice.dto.AllocationResponse;
import com.webknot.webtrak.allocationservice.entity.AllocationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AllocationService {

    AllocationResponse create(AllocationCreateRequest request, String createdBy);

    AllocationResponse getById(UUID id);

    Page<AllocationResponse> listAll(String projectCode, UUID userId, AllocationType allocationType, String search, Pageable pageable);

    List<AllocationResponse> listByUser(UUID userId);

    List<AllocationResponse> listByProject(UUID projectId);

    List<AllocationResponse> listExpiring(LocalDate from, LocalDate to, int days);

    void deactivateExpired();
}
