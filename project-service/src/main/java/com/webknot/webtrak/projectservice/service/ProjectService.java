package com.webknot.webtrak.projectservice.service;

import com.webknot.webtrak.projectservice.dto.ProjectCreateRequest;
import com.webknot.webtrak.projectservice.dto.ProjectResponse;
import com.webknot.webtrak.projectservice.dto.ProjectUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ProjectService {

    ProjectResponse create(ProjectCreateRequest request, String createdBy);

    List<ProjectResponse> createBulk(List<ProjectCreateRequest> requests, String createdBy);

    ProjectResponse getByProjectCode(String projectCode);

    ProjectResponse getById(UUID id);

    ProjectResponse update(UUID id, ProjectUpdateRequest request, String updatedBy);

    Page<ProjectResponse> listAll(String search, Pageable pageable);

    Page<ProjectResponse> listByManager(String managerUserId, Pageable pageable);

    Page<ProjectResponse> listByEmployee(String employeeUserId, Pageable pageable);
}
