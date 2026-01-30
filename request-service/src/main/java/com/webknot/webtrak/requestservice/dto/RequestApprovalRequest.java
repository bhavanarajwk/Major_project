package com.webknot.webtrak.requestservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestApprovalRequest {

    @NotNull
    private Boolean approved;

    private String message;
}
