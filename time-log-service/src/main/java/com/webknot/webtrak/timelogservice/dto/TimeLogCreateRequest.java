package com.webknot.webtrak.timelogservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeLogCreateRequest {

    @NotNull
    private UUID projectId;

    private String projectCode;

    @NotNull
    private LocalDate logDate;

    @NotNull
    @DecimalMin(value = "0", inclusive = true)
    @DecimalMax(value = "3", inclusive = true)
    private Double hours;

    private String description;
}
