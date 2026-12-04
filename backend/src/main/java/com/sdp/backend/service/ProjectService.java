
package com.sdp.backend.service;

import com.sdp.backend.dto.project.CreateProjectRequest;
import com.sdp.backend.dto.project.ProjectResponse;

import com.sdp.backend.entity.Project;

import com.sdp.backend.exception.ResourceConflictException;
import com.sdp.backend.exception.ResourceNotFoundException;

import com.sdp.backend.repository.ProjectRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(
            ProjectRepository projectRepository
    ) {
        this.projectRepository = projectRepository;
    }

    @Transactional
    public ProjectResponse createProject(
            CreateProjectRequest request
    ) {

        String projectName =
                request.project_name().trim();

        if (projectRepository.existsByProjectName(
                projectName
        )) {

            throw new ResourceConflictException(
                    "Project already exists: "
                            + projectName
            );
        }

        Project project = new Project(
                projectName,
                request.description()
        );

        try {

            Project savedProject =
                    projectRepository.saveAndFlush(
                            project
                    );

            return toResponse(savedProject);

        } catch (DataIntegrityViolationException exception) {

            throw new ResourceConflictException(
                    "Unable to create project due to "
                            + "a database constraint conflict"
            );
        }
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {

        return projectRepository
                .findAllByOrderByCreatedAtDescIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long id) {

        Project project = projectRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found: " + id
                        )
                );

        return toResponse(project);
    }

    private ProjectResponse toResponse(Project project) {

        return new ProjectResponse(

                project.getId(),

                project.getProjectName(),

                project.getDescription(),

                project.getCreatedAt()
                        .toInstant(ZoneOffset.UTC),

                project.getUpdatedAt()
                        .toInstant(ZoneOffset.UTC)
        );
    }
}
