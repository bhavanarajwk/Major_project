package com.webknot.webtrak.requestservice.dto;

import com.webknot.webtrak.requestservice.entity.RequestType;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestUpdateRequest {

    private RequestType requestType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Boolean halfDay;

    @Size(max = 200, message = "Comments cannot exceed 200 characters")
    private String comments;

    private String referenceFileUrl;
    private String compOffDetails;
}
