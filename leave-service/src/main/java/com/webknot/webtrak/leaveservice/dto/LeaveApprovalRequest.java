package com.webknot.webtrak.leaveservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveApprovalRequest {

    @NotNull
    private Boolean approved;

    private String message;
}
