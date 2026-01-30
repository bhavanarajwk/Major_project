package com.webknot.webtrak.projectservice.dto;

import com.webknot.webtrak.projectservice.entity.ProjectType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Update project request")
public class ProjectUpdateRequest {

    private String projectName;
    private ProjectType projectType;
    private String description;
}
