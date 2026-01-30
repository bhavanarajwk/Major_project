package com.webknot.webtrak.projectservice.dto;

import com.webknot.webtrak.projectservice.entity.ProjectType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Create project request")
public class ProjectCreateRequest {

    @NotBlank(message = "Project code is required")
    @Schema(required = true)
    private String projectCode;

    @NotBlank(message = "Project name is required")
    @Schema(required = true)
    private String projectName;

    @NotNull
    @Schema(required = true)
    private ProjectType projectType;

    @Schema(description = "Project description")
    private String description;
}
