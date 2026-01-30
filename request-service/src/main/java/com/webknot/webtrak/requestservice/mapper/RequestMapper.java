package com.webknot.webtrak.requestservice.mapper;

import com.webknot.webtrak.requestservice.dto.RequestResponse;
import com.webknot.webtrak.requestservice.entity.UserRequest;
import org.springframework.stereotype.Component;

@Component
public class RequestMapper {

    public RequestResponse toResponse(UserRequest r) {
        if (r == null) return null;
        return RequestResponse.builder()
                .id(r.getId())
                .userId(r.getUserId())
                .requestType(r.getRequestType())
                .fromDate(r.getFromDate())
                .toDate(r.getToDate())
                .halfDay(r.getHalfDay())
                .comments(r.getComments())
                .referenceFileUrl(r.getReferenceFileUrl())
                .compOffDetails(r.getCompOffDetails())
                .status(r.getStatus())
                .hrApprovedBy(r.getHrApprovedBy())
                .hrApprovedAt(r.getHrApprovedAt())
                .hrRejectionMessage(r.getHrRejectionMessage())
                .createdAt(r.getCreatedAt())
                .createdBy(r.getCreatedBy())
                .updatedAt(r.getUpdatedAt())
                .updatedBy(r.getUpdatedBy())
                .build();
    }
}
