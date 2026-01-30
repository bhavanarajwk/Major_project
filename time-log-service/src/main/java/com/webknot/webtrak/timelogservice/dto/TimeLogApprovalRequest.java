package com.webknot.webtrak.timelogservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeLogApprovalRequest {

    @NotNull
    private Boolean approved;

    private String message;
}
