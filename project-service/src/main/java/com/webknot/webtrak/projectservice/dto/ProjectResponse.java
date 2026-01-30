package com.webknot.webtrak.projectservice.dto;

import com.webknot.webtrak.projectservice.entity.ProjectType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Project response")
public class ProjectResponse {

    private UUID id;
    private String projectCode;
    private String projectName;
    private ProjectType projectType;
    private String description;
    private Instant createdAt;
    private String createdBy;
    private Instant updatedAt;
    private String updatedBy;
}
