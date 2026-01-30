package com.webknot.webtrak.leaveservice.dto;

import com.webknot.webtrak.leaveservice.entity.LeaveType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveApplyRequest {

    @NotNull
    private LeaveType leaveType;

    @NotNull
    private LocalDate fromDate;

    @NotNull
    private LocalDate toDate;

    @Builder.Default
    private Boolean halfDay = false;

    @Size(max = 200, message = "Comments cannot exceed 200 characters")
    private String comments;

    private String referenceFileUrl;
}
