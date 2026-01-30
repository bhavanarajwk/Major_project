package com.webknot.webtrak.projectservice.mapper;

import com.webknot.webtrak.projectservice.dto.ProjectResponse;
import com.webknot.webtrak.projectservice.dto.ProjectUpdateRequest;
import com.webknot.webtrak.projectservice.entity.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        if (project == null) return null;
        return ProjectResponse.builder()
                .id(project.getId())
                .projectCode(project.getProjectCode())
                .projectName(project.getProjectName())
                .projectType(project.getProjectType())
                .description(project.getDescription())
                .createdAt(project.getCreatedAt())
                .createdBy(project.getCreatedBy())
                .updatedAt(project.getUpdatedAt())
                .updatedBy(project.getUpdatedBy())
                .build();
    }

    public void updateEntity(Project project, ProjectUpdateRequest request) {
        if (request.getProjectName() != null) project.setProjectName(request.getProjectName());
        if (request.getProjectType() != null) project.setProjectType(request.getProjectType());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
    }
}
