package com.webknot.webtrak.requestservice.service.impl;

import com.webknot.webtrak.requestservice.dto.*;
import com.webknot.webtrak.requestservice.entity.*;
import com.webknot.webtrak.requestservice.exception.BadRequestException;
import com.webknot.webtrak.requestservice.exception.ResourceNotFoundException;
import com.webknot.webtrak.requestservice.mapper.RequestMapper;
import com.webknot.webtrak.requestservice.repository.RequestManagerApprovalRepository;
import com.webknot.webtrak.requestservice.repository.UserRequestRepository;
import com.webknot.webtrak.requestservice.service.RequestService;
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

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RequestServiceImpl implements RequestService {

    private final UserRequestRepository userRequestRepository;
    private final RequestManagerApprovalRepository requestManagerApprovalRepository;
    private final RequestMapper requestMapper;

    @Override
    public RequestResponse create(UUID userId, RequestCreateRequest request, String createdBy) {
        if (request.getToDate().isBefore(request.getFromDate())) {
            throw new BadRequestException("To date must be after or equal to from date");
        }
        if (request.getRequestType() == RequestType.COMP_OFF && (request.getCompOffDetails() == null || request.getCompOffDetails().isBlank())) {
            throw new BadRequestException("COMP_OFF requires comp-off details");
        }
        if (request.getComments() != null && request.getComments().length() > 200) {
            throw new BadRequestException("Comments cannot exceed 200 characters");
        }
        List<RequestStatus> overlappingStatuses = List.of(RequestStatus.PENDING_MANAGER, RequestStatus.PENDING_HR, RequestStatus.APPROVED);
        List<UserRequest> overlapping = userRequestRepository.findOverlapping(userId, request.getFromDate(), request.getToDate(), overlappingStatuses);
        if (!overlapping.isEmpty()) {
            throw new BadRequestException("Another pending or approved request exists for the same period");
        }
        UserRequest userRequest = UserRequest.builder()
                .userId(userId)
                .requestType(request.getRequestType())
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .halfDay(request.getHalfDay() != null ? request.getHalfDay() : false)
                .comments(request.getComments())
                .referenceFileUrl(request.getReferenceFileUrl())
                .compOffDetails(request.getCompOffDetails())
                .status(RequestStatus.PENDING_MANAGER)
                .createdBy(createdBy)
                .deleted(false)
                .build();
        userRequest = userRequestRepository.save(userRequest);
        log.info("Request created: {} for user {}", userRequest.getId(), userId);
        return requestMapper.toResponse(userRequest);
    }

    @Override
    public RequestResponse update(UUID requestId, UUID userId, RequestUpdateRequest request, String updatedBy) {
        UserRequest userRequest = userRequestRepository.findByIdAndDeletedFalse(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("UserRequest", "id", requestId));
        if (!userRequest.getUserId().equals(userId)) {
            throw new BadRequestException("Cannot update another user's request");
        }
        if (userRequest.getStatus() != RequestStatus.PENDING_MANAGER && userRequest.getStatus() != RequestStatus.PENDING_HR) {
            throw new BadRequestException("Can update only pending requests");
        }
        if (request.getFromDate() != null) userRequest.setFromDate(request.getFromDate());
        if (request.getToDate() != null) userRequest.setToDate(request.getToDate());
        if (request.getHalfDay() != null) userRequest.setHalfDay(request.getHalfDay());
        if (request.getComments() != null) userRequest.setComments(request.getComments());
        if (request.getReferenceFileUrl() != null) userRequest.setReferenceFileUrl(request.getReferenceFileUrl());
        if (request.getCompOffDetails() != null) userRequest.setCompOffDetails(request.getCompOffDetails());
        if (request.getRequestType() != null) userRequest.setRequestType(request.getRequestType());
        userRequest.setUpdatedBy(updatedBy);
        userRequest = userRequestRepository.save(userRequest);
        return requestMapper.toResponse(userRequest);
    }

    @Override
    public void delete(UUID requestId, UUID userId, boolean isHr) {
        UserRequest userRequest = userRequestRepository.findByIdAndDeletedFalse(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("UserRequest", "id", requestId));
        if (!isHr && !userRequest.getUserId().equals(userId)) {
            throw new BadRequestException("Cannot delete another user's request");
        }
        if (userRequest.getStatus() != RequestStatus.PENDING_MANAGER && userRequest.getStatus() != RequestStatus.PENDING_HR) {
            throw new BadRequestException("Can delete only pending requests");
        }
        userRequest.setDeleted(true);
        userRequestRepository.save(userRequest);
        log.info("Request deleted: {}", requestId);
    }

    @Override
    @Transactional(readOnly = true)
    public RequestResponse getById(UUID id) {
        UserRequest userRequest = userRequestRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserRequest", "id", id));
        return requestMapper.toResponse(userRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestResponse> getMyRequests(UUID userId, RequestType requestType, LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        Page<UserRequest> page = userRequestRepository.findAllFiltered(userId, requestType, fromDate, toDate, pageable);
        return page.getContent().stream().map(requestMapper::toResponse).toList();
    }

    @Override
    public RequestResponse managerApprove(UUID requestId, UUID projectId, UUID managerUserId, RequestApprovalRequest request) {
        UserRequest userRequest = userRequestRepository.findByIdAndDeletedFalse(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("UserRequest", "id", requestId));
        if (userRequest.getUserId().equals(managerUserId)) {
            throw new BadRequestException("Self-approval not allowed");
        }
        if (userRequest.getStatus() != RequestStatus.PENDING_MANAGER) {
            throw new BadRequestException("Request is not pending manager approval");
        }
        if (!request.getApproved() && (request.getMessage() == null || request.getMessage().isBlank())) {
            throw new BadRequestException("Rejection requires a message");
        }
        if (requestManagerApprovalRepository.findByRequestIdAndProjectId(requestId, projectId).isPresent()) {
            throw new BadRequestException("Cannot approve/reject same request twice");
        }
        RequestManagerApproval approval = RequestManagerApproval.builder()
                .requestId(requestId)
                .projectId(projectId)
                .managerUserId(managerUserId)
                .approved(request.getApproved())
                .message(request.getMessage())
                .build();
        requestManagerApprovalRepository.save(approval);
        if (request.getApproved()) {
            userRequest.setStatus(RequestStatus.PENDING_HR);
        } else {
            userRequest.setStatus(RequestStatus.REJECTED);
        }
        userRequest = userRequestRepository.save(userRequest);
        return requestMapper.toResponse(userRequest);
    }

    @Override
    public RequestResponse hrApprove(UUID requestId, String hrUserId, RequestApprovalRequest request) {
        UserRequest userRequest = userRequestRepository.findByIdAndDeletedFalse(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("UserRequest", "id", requestId));
        if (userRequest.getStatus() == RequestStatus.APPROVED || userRequest.getStatus() == RequestStatus.REJECTED) {
            throw new BadRequestException("Request already has final status");
        }
        if (!request.getApproved() && (request.getMessage() == null || request.getMessage().isBlank())) {
            throw new BadRequestException("Rejection requires a message");
        }
        userRequest.setHrApprovedBy(hrUserId);
        userRequest.setHrApprovedAt(Instant.now());
        userRequest.setHrRejectionMessage(request.getMessage());
        userRequest.setStatus(request.getApproved() ? RequestStatus.APPROVED : RequestStatus.REJECTED);
        userRequest = userRequestRepository.save(userRequest);
        return requestMapper.toResponse(userRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RequestResponse> listAll(UUID userId, RequestType requestType, LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        return userRequestRepository.findAllFiltered(userId, requestType, fromDate, toDate, pageable)
                .map(requestMapper::toResponse);
    }
}
