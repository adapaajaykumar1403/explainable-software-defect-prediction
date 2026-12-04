
package com.sdp.backend.controller;

import com.sdp.backend.dto.project.CreateProjectRequest;
import com.sdp.backend.dto.project.ProjectResponse;

import com.sdp.backend.dto.dataset.DatasetUploadResponse;
import com.sdp.backend.dto.dataset.StoredDatasetResponse;

import com.sdp.backend.service.ProjectService;
import com.sdp.backend.service.DatasetPersistenceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    private final DatasetPersistenceService
            datasetPersistenceService;

    public ProjectController(
            ProjectService projectService,
            DatasetPersistenceService datasetPersistenceService
    ) {

        this.projectService = projectService;

        this.datasetPersistenceService =
                datasetPersistenceService;
    }


    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request
    ) {

        ProjectResponse response =
                projectService.createProject(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping
    public List<ProjectResponse> getAllProjects() {

        return projectService.getAllProjects();
    }


    @GetMapping("/{id}")
    public ProjectResponse getProject(
            @PathVariable("id") Long id
    ) {

        return projectService.getProject(id);
    }


    @PostMapping(
            value = "/{id}/datasets",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<DatasetUploadResponse> uploadDataset(

            @PathVariable("id") Long projectId,

            @RequestParam("dataset_name") String datasetName,

            @RequestParam("project_version") String projectVersion,

            @RequestParam("file") MultipartFile file
    ) {

        DatasetUploadResponse response =
                datasetPersistenceService.uploadDataset(
                        projectId,
                        datasetName,
                        projectVersion,
                        file
                );

        HttpStatus status = response.duplicate()
                ? HttpStatus.OK
                : HttpStatus.CREATED;

        return ResponseEntity
                .status(status)
                .body(response);
    }


    @GetMapping("/{id}/datasets")
    public List<StoredDatasetResponse> getProjectDatasets(
            @PathVariable("id") Long projectId
    ) {

        return datasetPersistenceService
                .getProjectDatasets(projectId);
    }
}
