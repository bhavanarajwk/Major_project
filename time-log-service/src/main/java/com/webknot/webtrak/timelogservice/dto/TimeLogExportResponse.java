package com.webknot.webtrak.timelogservice.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeLogExportResponse {

    private List<TimeLogExportRow> rows;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeLogExportRow {
        private LocalDate date;
        private UUID userId;
        private UUID projectId;
        private String projectCode;
        private Double allocatedHours;
        private Double loggedHours;
        private String description;
    }
}
