package com.webknot.webtrak.leaveservice.dto;

import com.webknot.webtrak.leaveservice.entity.LeaveType;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveUpdateRequest {

    private LeaveType leaveType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Boolean halfDay;

    @Size(max = 200, message = "Comments cannot exceed 200 characters")
    private String comments;

    private String referenceFileUrl;
}
