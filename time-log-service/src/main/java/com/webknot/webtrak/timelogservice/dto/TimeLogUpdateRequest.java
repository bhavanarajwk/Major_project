package com.webknot.webtrak.timelogservice.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeLogUpdateRequest {

    private UUID projectId;
    private String projectCode;
    private LocalDate logDate;

    @DecimalMin(value = "0", inclusive = true)
    @DecimalMax(value = "3", inclusive = true)
    private Double hours;

    private String description;
}
