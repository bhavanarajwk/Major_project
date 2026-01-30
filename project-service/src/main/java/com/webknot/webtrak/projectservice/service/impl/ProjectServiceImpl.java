package com.webknot.webtrak.projectservice.service.impl;

import com.webknot.webtrak.projectservice.dto.ProjectCreateRequest;
import com.webknot.webtrak.projectservice.dto.ProjectResponse;
import com.webknot.webtrak.projectservice.dto.ProjectUpdateRequest;
import com.webknot.webtrak.projectservice.entity.Project;
import com.webknot.webtrak.projectservice.exception.BadRequestException;
import com.webknot.webtrak.projectservice.exception.ResourceNotFoundException;
import com.webknot.webtrak.projectservice.mapper.ProjectMapper;
import com.webknot.webtrak.projectservice.repository.ProjectRepository;
import com.webknot.webtrak.projectservice.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    @Override
    public ProjectResponse create(ProjectCreateRequest request, String createdBy) {
        if (projectRepository.existsByProjectCodeAndDeletedFalse(request.getProjectCode())) {
            throw new BadRequestException("Project code already exists: " + request.getProjectCode());
        }
        if (projectRepository.existsByProjectNameAndDeletedFalse(request.getProjectName())) {
            throw new BadRequestException("Project name already exists: " + request.getProjectName());
        }
        Project project = Project.builder()
                .projectCode(request.getProjectCode())
                .projectName(request.getProjectName())
                .projectType(request.getProjectType())
                .description(request.getDescription())
                .createdBy(createdBy)
                .deleted(false)
                .build();
        project = projectRepository.save(project);
        log.info("Created project: {}", project.getProjectCode());
        return projectMapper.toResponse(project);
    }

    @Override
    public List<ProjectResponse> createBulk(List<ProjectCreateRequest> requests, String createdBy) {
        return requests.stream().map(r -> create(r, createdBy)).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getByProjectCode(String projectCode) {
        Project project = projectRepository.findByProjectCodeAndDeletedFalse(projectCode)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "projectCode", projectCode));
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getById(UUID id) {
        Project project = projectRepository.findById(id)
                .filter(p -> !Boolean.TRUE.equals(p.getDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        return projectMapper.toResponse(project);
    }

    @Override
    public ProjectResponse update(UUID id, ProjectUpdateRequest request, String updatedBy) {
        Project project = projectRepository.findById(id)
                .filter(p -> !Boolean.TRUE.equals(p.getDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        if (request.getProjectName() != null && !request.getProjectName().equals(project.getProjectName())
                && projectRepository.existsByProjectNameAndDeletedFalse(request.getProjectName())) {
            throw new BadRequestException("Project name already exists: " + request.getProjectName());
        }
        projectMapper.updateEntity(project, request);
        project.setUpdatedBy(updatedBy);
        project = projectRepository.save(project);
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjectResponse> listAll(String search, Pageable pageable) {
        return projectRepository.findAllBySearch(search, pageable).map(projectMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjectResponse> listByManager(String managerUserId, Pageable pageable) {
        return projectRepository.findAllBySearch(null, pageable).map(projectMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProjectResponse> listByEmployee(String employeeUserId, Pageable pageable) {
        return projectRepository.findAllBySearch(null, pageable).map(projectMapper::toResponse);
    }
}
