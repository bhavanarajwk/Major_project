package com.webknot.webtrak.timelogservice.service.impl;

import com.webknot.webtrak.timelogservice.dto.*;
import com.webknot.webtrak.timelogservice.entity.TimeLog;
import com.webknot.webtrak.timelogservice.entity.TimeLogStatus;
import com.webknot.webtrak.timelogservice.exception.BadRequestException;
import com.webknot.webtrak.timelogservice.exception.ResourceNotFoundException;
import com.webknot.webtrak.timelogservice.mapper.TimeLogMapper;
import com.webknot.webtrak.timelogservice.repository.TimeLogRepository;
import com.webknot.webtrak.timelogservice.service.TimeLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TimeLogServiceImpl implements TimeLogService {

    private final TimeLogRepository timeLogRepository;
    private final TimeLogMapper timeLogMapper;

    @Override
    public TimeLogResponse create(UUID userId, TimeLogCreateRequest request, String createdBy) {
        if (request.getHours() == null || request.getHours() < 0 || request.getHours() > 3) {
            throw new BadRequestException("Hours must be between 0 and 3 per entry");
        }
        TimeLog timeLog = TimeLog.builder()
                .userId(userId)
                .projectId(request.getProjectId())
                .projectCode(request.getProjectCode())
                .logDate(request.getLogDate())
                .hours(request.getHours())
                .description(request.getDescription())
                .status(TimeLogStatus.SUBMITTED)
                .createdBy(createdBy)
                .deleted(false)
                .build();
        timeLog = timeLogRepository.save(timeLog);
        log.info("Time log created: {} for user {} project {}", timeLog.getId(), userId, request.getProjectId());
        return timeLogMapper.toResponse(timeLog);
    }

    @Override
    public TimeLogResponse update(UUID timeLogId, UUID userId, TimeLogUpdateRequest request, String updatedBy) {
        TimeLog timeLog = timeLogRepository.findByIdAndDeletedFalse(timeLogId)
                .orElseThrow(() -> new ResourceNotFoundException("TimeLog", "id", timeLogId));
        if (!timeLog.getUserId().equals(userId)) {
            throw new BadRequestException("Cannot update another user's time log");
        }
        if (timeLog.getStatus() != TimeLogStatus.SUBMITTED) {
            throw new BadRequestException("Can edit only time logs with status SUBMITTED");
        }
        if (request.getHours() != null && (request.getHours() < 0 || request.getHours() > 3)) {
            throw new BadRequestException("Hours must be between 0 and 3");
        }
        if (request.getProjectId() != null) timeLog.setProjectId(request.getProjectId());
        if (request.getProjectCode() != null) timeLog.setProjectCode(request.getProjectCode());
        if (request.getLogDate() != null) timeLog.setLogDate(request.getLogDate());
        if (request.getHours() != null) timeLog.setHours(request.getHours());
        if (request.getDescription() != null) timeLog.setDescription(request.getDescription());
        timeLog.setUpdatedBy(updatedBy);
        timeLog = timeLogRepository.save(timeLog);
        return timeLogMapper.toResponse(timeLog);
    }

    @Override
    public void delete(UUID timeLogId, UUID userId) {
        TimeLog timeLog = timeLogRepository.findByIdAndDeletedFalse(timeLogId)
                .orElseThrow(() -> new ResourceNotFoundException("TimeLog", "id", timeLogId));
        if (!timeLog.getUserId().equals(userId)) {
            throw new BadRequestException("Cannot delete another user's time log");
        }
        if (timeLog.getStatus() != TimeLogStatus.SUBMITTED) {
            throw new BadRequestException("Can delete only time logs with status SUBMITTED");
        }
        timeLog.setDeleted(true);
        timeLogRepository.save(timeLog);
        log.info("Time log deleted: {}", timeLogId);
    }

    @Override
    @Transactional(readOnly = true)
    public TimeLogResponse getById(UUID id) {
        TimeLog timeLog = timeLogRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("TimeLog", "id", id));
        return timeLogMapper.toResponse(timeLog);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimeLogResponse> getMyTimeLogs(UUID userId, Pageable pageable) {
        return timeLogRepository.findByUserIdAndDeletedFalseOrderByLogDateDesc(userId, pageable)
                .map(timeLogMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimeLogResponse> listAll(UUID userId, UUID projectId, LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        return timeLogRepository.findAllFiltered(userId, projectId, fromDate, toDate, pageable)
                .map(timeLogMapper::toResponse);
    }

    @Override
    public TimeLogResponse approve(UUID timeLogId, String managerUserId, TimeLogApprovalRequest request) {
        TimeLog timeLog = timeLogRepository.findByIdAndDeletedFalse(timeLogId)
                .orElseThrow(() -> new ResourceNotFoundException("TimeLog", "id", timeLogId));
        if (timeLog.getStatus() != TimeLogStatus.SUBMITTED) {
            throw new BadRequestException("Time log is not in SUBMITTED status");
        }
        if (!request.getApproved() && (request.getMessage() == null || request.getMessage().isBlank())) {
            throw new BadRequestException("Rejection requires a message");
        }
        timeLog.setApprovedBy(managerUserId);
        timeLog.setApprovedAt(Instant.now());
        timeLog.setRejectionMessage(request.getMessage());
        timeLog.setStatus(request.getApproved() ? TimeLogStatus.APPROVED : TimeLogStatus.REJECTED);
        timeLog = timeLogRepository.save(timeLog);
        return timeLogMapper.toResponse(timeLog);
    }

    @Override
    public List<TimeLogResponse> approveBatch(UUID userId, UUID projectId, LocalDate fromDate, LocalDate toDate, String managerUserId, TimeLogApprovalRequest request) {
        Page<TimeLog> page = timeLogRepository.findAllFiltered(userId, projectId, fromDate, toDate, Pageable.unpaged());
        List<TimeLog> submitted = page.getContent().stream()
                .filter(t -> t.getStatus() == TimeLogStatus.SUBMITTED)
                .toList();
        for (TimeLog t : submitted) {
            t.setApprovedBy(managerUserId);
            t.setApprovedAt(Instant.now());
            t.setRejectionMessage(request.getMessage());
            t.setStatus(request.getApproved() ? TimeLogStatus.APPROVED : TimeLogStatus.REJECTED);
            timeLogRepository.save(t);
        }
        return submitted.stream().map(timeLogMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Double getTotalHoursForDay(UUID userId, LocalDate logDate) {
        Double sum = timeLogRepository.sumHoursByUserIdAndLogDate(userId, logDate);
        return sum != null ? sum : 0.0;
    }

    @Override
    @Transactional(readOnly = true)
    public TimeLogExportResponse export(UUID userId, UUID projectId, LocalDate fromDate, LocalDate toDate) {
        Page<TimeLog> page = timeLogRepository.findAllFiltered(userId, projectId, fromDate, toDate, Pageable.unpaged());
        List<TimeLogExportResponse.TimeLogExportRow> rows = page.getContent().stream()
                .map(t -> new TimeLogExportResponse.TimeLogExportRow(
                        t.getLogDate(),
                        t.getUserId(),
                        t.getProjectId(),
                        t.getProjectCode(),
                        null,
                        t.getHours(),
                        t.getDescription()))
                .collect(Collectors.toList());
        return TimeLogExportResponse.builder().rows(rows).build();
    }
}
