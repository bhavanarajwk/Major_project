package com.webknot.webtrak.timelogservice.service;

import com.webknot.webtrak.timelogservice.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TimeLogService {

    TimeLogResponse create(UUID userId, TimeLogCreateRequest request, String createdBy);

    TimeLogResponse update(UUID timeLogId, UUID userId, TimeLogUpdateRequest request, String updatedBy);

    void delete(UUID timeLogId, UUID userId);

    TimeLogResponse getById(UUID id);

    Page<TimeLogResponse> getMyTimeLogs(UUID userId, Pageable pageable);

    Page<TimeLogResponse> listAll(UUID userId, UUID projectId, LocalDate fromDate, LocalDate toDate, Pageable pageable);

    TimeLogResponse approve(UUID timeLogId, String managerUserId, TimeLogApprovalRequest request);

    List<TimeLogResponse> approveBatch(UUID userId, UUID projectId, LocalDate fromDate, LocalDate toDate, String managerUserId, TimeLogApprovalRequest request);

    Double getTotalHoursForDay(UUID userId, LocalDate logDate);

    TimeLogExportResponse export(UUID userId, UUID projectId, LocalDate fromDate, LocalDate toDate);
}
