package com.webknot.webtrak.leaveservice.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalanceResponse {

    private UUID userId;
    private Integer year;
    private Double primaryBalance;
    private Double secondaryBalance;
    private Double carryForward;
    private Double totalBalance;
}
