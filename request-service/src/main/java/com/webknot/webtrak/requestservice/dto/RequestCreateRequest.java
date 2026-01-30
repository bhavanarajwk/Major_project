package com.webknot.webtrak.requestservice.dto;

import com.webknot.webtrak.requestservice.entity.RequestType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestCreateRequest {

    @NotNull
    private RequestType requestType;

    @NotNull
    private LocalDate fromDate;

    @NotNull
    private LocalDate toDate;

    @Builder.Default
    private Boolean halfDay = false;

    @NotBlank(message = "Comments are required")
    @Size(max = 200, message = "Comments cannot exceed 200 characters")
    private String comments;

    private String referenceFileUrl;

    private String compOffDetails;
}
