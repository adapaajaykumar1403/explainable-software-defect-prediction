
package com.sdp.backend.service;

import com.sdp.backend.dto.dataset.*;
import com.sdp.backend.dto.ml.ComponentInput;
import com.sdp.backend.dto.ml.PredictionRequest;

import com.sdp.backend.entity.*;

import com.sdp.backend.exception.InvalidDatasetException;
import com.sdp.backend.exception.ResourceNotFoundException;

import com.sdp.backend.repository.*;

import com.sdp.backend.util.FileHashUtil;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DatasetPersistenceService {

    private static final String METRIC_SCHEMA_VERSION =
            "promise-20-v1";

    private final ProjectRepository projectRepository;

    private final DatasetRepository datasetRepository;

    private final DatasetComponentRepository
            componentRepository;

    private final CsvProcessingService csvProcessingService;

    public DatasetPersistenceService(
            ProjectRepository projectRepository,
            DatasetRepository datasetRepository,
            DatasetComponentRepository componentRepository,
            CsvProcessingService csvProcessingService
    ) {

        this.projectRepository = projectRepository;

        this.datasetRepository = datasetRepository;

        this.componentRepository = componentRepository;

        this.csvProcessingService = csvProcessingService;
    }

    @Transactional
    public DatasetUploadResponse uploadDataset(
            Long projectId,
            String datasetName,
            String projectVersion,
            MultipartFile file
    ) {

        if (datasetName == null
                || datasetName.isBlank()
                || datasetName.trim().length() > 200) {

            throw new InvalidDatasetException(
                    "Dataset name must contain "
                            + "between 1 and 200 characters"
            );
        }

        if (projectVersion == null
                || projectVersion.isBlank()
                || projectVersion.trim().length() > 100) {

            throw new InvalidDatasetException(
                    "Project version must contain "
                            + "between 1 and 100 characters"
            );
        }

        datasetName = datasetName.trim();

        projectVersion = projectVersion.trim();

        // 1. Validate and parse the CSV.

        ParsedDataset parsed =
                csvProcessingService.parse(file);

        String sourceFilename = parsed.fileName();

        if (sourceFilename != null
                && sourceFilename.length() > 255) {

            throw new InvalidDatasetException(
                    "Source filename exceeds 255 characters"
            );
        }

        // 2. Calculate the content fingerprint.

        String contentHash =
                FileHashUtil.calculateSha256(file);

        // 3. Retrieve and lock the associated project.

        Project project = projectRepository
                .findByIdForUpdate(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found: " + projectId
                        )
                );

        // 4. Check whether this snapshot already exists.

        Optional<Dataset> existing =
                datasetRepository
                        .findByProject_IdAndProjectVersionAndSourceTypeAndMetricSchemaVersionAndContentSha256(
                                projectId,
                                projectVersion,
                                SourceType.CSV_UPLOAD,
                                METRIC_SCHEMA_VERSION,
                                contentHash
                        );

        if (existing.isPresent()) {

            return new DatasetUploadResponse(

                    true,

                    "Identical dataset already exists",

                    toDatasetResponse(existing.get())
            );
        }

        // 5. Calculate dataset label information.

        boolean hasLabels = parsed.hasActualLabels();

        int totalComponents = parsed.components().size();

        Integer actualDefective = null;

        Integer actualNonDefective = null;

        if (hasLabels) {

            actualDefective = (int) parsed.actualLabels()
                    .values()
                    .stream()
                    .filter(label -> label == 1)
                    .count();

            actualNonDefective =
                    totalComponents - actualDefective;
        }

        // 6. Create and persist dataset metadata.

        Dataset dataset = new Dataset(

                project,

                datasetName,

                projectVersion,

                SourceType.CSV_UPLOAD,

                sourceFilename,

                METRIC_SCHEMA_VERSION,

                contentHash,

                totalComponents,

                hasLabels,

                actualDefective,

                actualNonDefective
        );

        Dataset savedDataset =
                datasetRepository.save(dataset);

        // 7. Convert parsed components into entities.

        List<DatasetComponent> components =
                new ArrayList<>(totalComponents);

        for (int i = 0; i < totalComponents; i++) {

            ComponentInput input =
                    parsed.components().get(i);

            Integer actualLabel =
                    parsed.actualLabels()
                            .get(input.component());

            DatasetComponent component =
                    new DatasetComponent(

                            savedDataset,

                            input.component(),

                            i,

                            input.metrics(),

                            actualLabel
                    );

            components.add(component);
        }

        // 8. Persist all component records.

        componentRepository.saveAll(components);

        componentRepository.flush();

        // 9. Return the permanent dataset ID.

        return new DatasetUploadResponse(

                false,

                "Dataset uploaded successfully",

                toDatasetResponse(savedDataset)
        );
    }

    @Transactional(readOnly = true)
    public StoredDatasetResponse getDataset(Long datasetId) {

        Dataset dataset = findDataset(datasetId);

        return toDatasetResponse(dataset);
    }


    @Transactional(readOnly = true)
    public List<StoredDatasetResponse> getProjectDatasets(
            Long projectId
    ) {

        if (!projectRepository.existsById(projectId)) {

            throw new ResourceNotFoundException(
                    "Project not found: " + projectId
            );
        }

        return datasetRepository
                .findByProject_IdOrderByCreatedAtDescIdDesc(
                        projectId
                )
                .stream()
                .map(this::toDatasetResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<StoredComponentResponse> getDatasetComponents(
            Long datasetId
    ) {

        findDataset(datasetId);

        return componentRepository
                .findByDataset_IdOrderByComponentOrderAsc(
                        datasetId
                )
                .stream()
                .map(component ->
                        new StoredComponentResponse(

                                component.getId(),

                                component.getComponentName(),

                                component.getComponentOrder(),

                                component.getMetrics()
                                        .toSoftwareMetrics(),

                                component.getActualDefectLabel()
                        )
                )
                .toList();
    }

    @Transactional(readOnly = true)
    public PredictionRequest buildPredictionRequest(
            Long datasetId
    ) {

        Dataset dataset = findDataset(datasetId);

        if (!METRIC_SCHEMA_VERSION.equals(
                dataset.getMetricSchemaVersion()
        )) {

            throw new InvalidDatasetException(
                    "Dataset metric schema is not compatible "
                            + "with the current prediction pipeline"
            );
        }

        List<ComponentInput> components =
                componentRepository
                        .findByDataset_IdOrderByComponentOrderAsc(
                                datasetId
                        )
                        .stream()
                        .map(DatasetComponent::toComponentInput)
                        .toList();

        if (components.size() != dataset.getTotalComponents()
                || components.isEmpty()
                || components.size() > 1000) {

            throw new IllegalStateException(
                    "Stored dataset has an invalid component count"
            );
        }

        return new PredictionRequest(components);
    }

    private Dataset findDataset(Long datasetId) {

        return datasetRepository
                .findById(datasetId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Dataset not found: " + datasetId
                        )
                );
    }


    private StoredDatasetResponse toDatasetResponse(
            Dataset dataset
    ) {

        return new StoredDatasetResponse(

                dataset.getId(),

                dataset.getProject().getId(),

                dataset.getDatasetName(),

                dataset.getProjectVersion(),

                dataset.getSourceType().name(),

                dataset.getSourceFilename(),

                dataset.getMetricSchemaVersion(),

                dataset.getContentSha256(),

                dataset.getTotalComponents(),

                dataset.isActualLabelsAvailable(),

                dataset.getActualDefective(),

                dataset.getActualNonDefective(),

                dataset.getCreatedAt()
                        .toInstant(ZoneOffset.UTC)
        );
    }
}