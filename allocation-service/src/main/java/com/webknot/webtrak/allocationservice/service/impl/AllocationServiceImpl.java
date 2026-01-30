package com.webknot.webtrak.allocationservice.service.impl;

import com.webknot.webtrak.allocationservice.dto.AllocationCreateRequest;
import com.webknot.webtrak.allocationservice.dto.AllocationResponse;
import com.webknot.webtrak.allocationservice.entity.Allocation;
import com.webknot.webtrak.allocationservice.entity.AllocationType;
import com.webknot.webtrak.allocationservice.exception.BadRequestException;
import com.webknot.webtrak.allocationservice.exception.ResourceNotFoundException;
import com.webknot.webtrak.allocationservice.mapper.AllocationMapper;
import com.webknot.webtrak.allocationservice.repository.AllocationRepository;
import com.webknot.webtrak.allocationservice.service.AllocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AllocationServiceImpl implements AllocationService {

    private final AllocationRepository allocationRepository;
    private final AllocationMapper allocationMapper;

    @Override
    public AllocationResponse create(AllocationCreateRequest request, String createdBy) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date must be after start date");
        }
        if (request.getHoursPerDay() != null && (request.getHoursPerDay() < 0 || request.getHoursPerDay() > 8)) {
            throw new BadRequestException("Hours per day must be between 0 and 8");
        }
        Allocation allocation = Allocation.builder()
                .userId(request.getUserId())
                .projectId(request.getProjectId())
                .projectCode(request.getProjectCode())
                .allocationType(request.getAllocationType())
                .hoursPerDay(request.getHoursPerDay() != null ? request.getHoursPerDay() : 8.0)
                .roleName(request.getRoleName())
                .isManager(request.getIsManager() != null ? request.getIsManager() : false)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .lockedInDate(request.getLockedInDate())
                .active(true)
                .createdBy(createdBy)
                .deleted(false)
                .build();
        allocation = allocationRepository.save(allocation);
        log.info("Created allocation for user {} project {}", request.getUserId(), request.getProjectId());
        return allocationMapper.toResponse(allocation);
    }

    @Override
    @Transactional(readOnly = true)
    public AllocationResponse getById(UUID id) {
        Allocation a = allocationRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation", "id", id));
        return allocationMapper.toResponse(a);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AllocationResponse> listAll(String projectCode, UUID userId, AllocationType allocationType, String search, Pageable pageable) {
        return allocationRepository.findAllFiltered(projectCode, userId, allocationType, search, pageable)
                .map(allocationMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AllocationResponse> listByUser(UUID userId) {
        return allocationRepository.findByUserIdAndActiveTrueAndDeletedFalse(userId).stream()
                .map(allocationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AllocationResponse> listByProject(UUID projectId) {
        return allocationRepository.findByProjectIdAndActiveTrueAndDeletedFalse(projectId).stream()
                .map(allocationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AllocationResponse> listExpiring(LocalDate from, LocalDate to, int days) {
        return allocationRepository.findExpiring(from, to).stream()
                .map(allocationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Scheduled(cron = "0 0 0 * * ?")
    public void deactivateExpired() {
        LocalDate today = LocalDate.now();
        allocationRepository.findExpiring(today.minusYears(1), today).stream()
                .filter(a -> a.getEndDate().isBefore(today))
                .forEach(a -> {
                    a.setActive(false);
                    allocationRepository.save(a);
                });
        log.info("Deactivated expired allocations");
    }
}
