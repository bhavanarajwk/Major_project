package com.webknot.webtrak.leaveservice.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveSummaryResponse {

    private List<LeaveResponse> leaves;
    private LeaveBalanceResponse balance;
}
