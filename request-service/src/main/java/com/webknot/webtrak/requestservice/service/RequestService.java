package com.webknot.webtrak.requestservice.service;

import com.webknot.webtrak.requestservice.dto.*;
import com.webknot.webtrak.requestservice.entity.RequestType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RequestService {

    RequestResponse create(UUID userId, RequestCreateRequest request, String createdBy);

    RequestResponse update(UUID requestId, UUID userId, RequestUpdateRequest request, String updatedBy);

    void delete(UUID requestId, UUID userId, boolean isHr);

    RequestResponse getById(UUID id);

    List<RequestResponse> getMyRequests(UUID userId, RequestType requestType, LocalDate fromDate, LocalDate toDate, Pageable pageable);

    RequestResponse managerApprove(UUID requestId, UUID projectId, UUID managerUserId, RequestApprovalRequest request);

    RequestResponse hrApprove(UUID requestId, String hrUserId, RequestApprovalRequest request);

    Page<RequestResponse> listAll(UUID userId, RequestType requestType, LocalDate fromDate, LocalDate toDate, Pageable pageable);
}
