package com.webknot.webtrak.requestservice.dto;

import com.webknot.webtrak.requestservice.entity.RequestStatus;
import com.webknot.webtrak.requestservice.entity.RequestType;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestResponse {

    private UUID id;
    private UUID userId;
    private RequestType requestType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Boolean halfDay;
    private String comments;
    private String referenceFileUrl;
    private String compOffDetails;
    private RequestStatus status;
    private String hrApprovedBy;
    private Instant hrApprovedAt;
    private String hrRejectionMessage;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
}
