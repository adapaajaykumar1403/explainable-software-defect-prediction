
package com.sdp.backend.integration;

import com.sdp.backend.dto.dataset.*;
import com.sdp.backend.dto.ml.*;
import com.sdp.backend.dto.project.*;

import com.sdp.backend.entity.*;
import com.sdp.backend.exception.*;
import com.sdp.backend.repository.*;
import com.sdp.backend.service.*;
import com.sdp.backend.util.FileHashUtil;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DatasetPersistenceIntegrationTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private DatasetPersistenceService datasetService;

    @Autowired
    private CsvProcessingService csvProcessingService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DatasetRepository datasetRepository;

    @Autowired
    private DatasetComponentRepository componentRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void verifyTestDatabase() {

        String database = jdbcTemplate.queryForObject(
                "SELECT DATABASE()",
                String.class
        );

        assertEquals(
                "software_defect_prediction_test",
                database
        );
    }

    private ProjectResponse createProject() {

        return projectService.createProject(

                new CreateProjectRequest(
                        "Integration Project " + UUID.randomUUID(),
                        "Automated integration testing"
                )
        );
    }

    private DatasetUploadResponse uploadLabeled(
            Long projectId
    ) {

        return datasetService.uploadDataset(
                projectId,
                "Labeled Test Dataset",
                "1.0",
                DatasetTestFixtures.labeledCsv()
        );
    }

    @Test
    void shouldCreateAndPersistProject() {

        ProjectResponse response = createProject();

        assertNotNull(response.id());

        assertNotNull(response.created_at());

        assertNotNull(response.updated_at());

        entityManager.flush();

        entityManager.clear();

        Project stored = projectRepository
                .findById(response.id())
                .orElseThrow();

        assertEquals(
                response.project_name(),
                stored.getProjectName()
        );

        assertEquals(
                response.description(),
                stored.getDescription()
        );
    }


    @Test
    void shouldRetrieveProjectById() {

        ProjectResponse created = createProject();

        ProjectResponse retrieved =
                projectService.getProject(created.id());

        assertEquals(created.id(), retrieved.id());

        assertEquals(
                created.project_name(),
                retrieved.project_name()
        );
    }


    @Test
    void shouldRejectDuplicateProjectName() {

        ProjectResponse project = createProject();

        assertThrows(
                ResourceConflictException.class,
                () -> projectService.createProject(
                        new CreateProjectRequest(
                                project.project_name(),
                                "Duplicate"
                        )
                )
        );
    }


    @Test
    void shouldRejectUnknownProject() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.getProject(Long.MAX_VALUE)
        );
    }


    @Test
    void shouldEnforceUniqueProjectNameInDatabase() {

        ProjectResponse project = createProject();

        assertThrows(
                DataIntegrityViolationException.class,
                () -> projectRepository.saveAndFlush(
                        new Project(
                                project.project_name(),
                                "Database duplicate"
                        )
                )
        );
    }

    @Test
    void shouldPersistLabeledDataset() {

        ProjectResponse project = createProject();

        DatasetUploadResponse response =
                uploadLabeled(project.id());

        StoredDatasetResponse dataset = response.dataset();

        assertFalse(response.duplicate());

        assertNotNull(dataset.id());

        assertEquals(project.id(), dataset.project_id());

        assertEquals(2, dataset.total_components());

        assertTrue(dataset.actual_labels_available());

        assertEquals(1, dataset.actual_defective());

        assertEquals(1, dataset.actual_non_defective());

        assertEquals(
                2L,
                componentRepository.countByDataset_Id(
                        dataset.id()
                )
        );
    }


    @Test
    void shouldPersistUnlabeledDataset() {

        ProjectResponse project = createProject();

        DatasetUploadResponse response =
                datasetService.uploadDataset(
                        project.id(),
                        "Unlabeled Dataset",
                        "1.0",
                        DatasetTestFixtures.unlabeledCsv()
                );

        StoredDatasetResponse dataset = response.dataset();

        assertFalse(dataset.actual_labels_available());

        assertNull(dataset.actual_defective());

        assertNull(dataset.actual_non_defective());

        entityManager.flush();

        entityManager.clear();

        List<StoredComponentResponse> components =
                datasetService.getDatasetComponents(
                        dataset.id()
                );

        assertEquals(2, components.size());

        for (StoredComponentResponse component : components) {

            assertNull(component.actual_defect_label());
        }
    }


    @Test
    void shouldRetrieveStoredDataset() {

        ProjectResponse project = createProject();

        StoredDatasetResponse original =
                uploadLabeled(project.id()).dataset();

        entityManager.flush();

        entityManager.clear();

        StoredDatasetResponse retrieved =
                datasetService.getDataset(original.id());

        assertEquals(original.id(), retrieved.id());

        assertEquals(
                original.dataset_name(),
                retrieved.dataset_name()
        );

        assertEquals(
                original.content_sha256(),
                retrieved.content_sha256()
        );

        assertEquals(2, retrieved.total_components());
    }


    @Test
    void shouldListDatasetsForCorrectProject() {

        ProjectResponse first = createProject();

        ProjectResponse second = createProject();

        StoredDatasetResponse firstDataset =
                uploadLabeled(first.id()).dataset();

        uploadLabeled(second.id());

        List<StoredDatasetResponse> datasets =
                datasetService.getProjectDatasets(first.id());

        assertEquals(1, datasets.size());

        assertEquals(
                firstDataset.id(),
                datasets.get(0).id()
        );

        assertEquals(
                first.id(),
                datasets.get(0).project_id()
        );
    }


    @Test
    void shouldRejectUnknownDataset() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> datasetService.getDataset(Long.MAX_VALUE)
        );
    }

    @Test
    void shouldPreserveAllTwentyMetrics() {

        ProjectResponse project = createProject();

        ParsedDataset original =
                csvProcessingService.parse(
                        DatasetTestFixtures.labeledCsv()
                );

        Long datasetId =
                uploadLabeled(project.id()).dataset().id();

        entityManager.flush();

        entityManager.clear();

        List<StoredComponentResponse> stored =
                datasetService.getDatasetComponents(datasetId);

        assertEquals(
                original.components().size(),
                stored.size()
        );

        for (int i = 0; i < stored.size(); i++) {

            ComponentInput expected =
                    original.components().get(i);

            StoredComponentResponse actual = stored.get(i);

            assertEquals(
                    expected.component(),
                    actual.component()
            );

            assertEquals(
                    expected.metrics(),
                    actual.metrics()
            );

            assertEquals(
                    original.actualLabels()
                            .get(expected.component()),
                    actual.actual_defect_label()
            );
        }
    }


    @Test
    void shouldPreserveComponentOrder() {

        ProjectResponse project = createProject();

        Long datasetId =
                uploadLabeled(project.id()).dataset().id();

        entityManager.flush();

        entityManager.clear();

        List<StoredComponentResponse> components =
                datasetService.getDatasetComponents(datasetId);

        List<Integer> actualOrder = components.stream()
                .map(StoredComponentResponse::component_order)
                .toList();

        List<Integer> expectedOrder =
                IntStream.range(0, components.size())
                        .boxed()
                        .toList();

        assertEquals(expectedOrder, actualOrder);

        assertEquals(
                "com.example.ClassA",
                components.get(0).component()
        );

        assertEquals(
                "com.example.ClassB",
                components.get(1).component()
        );
    }


    @Test
    void shouldReconstructPredictionRequestFromDatabase() {

        ProjectResponse project = createProject();

        ParsedDataset original =
                csvProcessingService.parse(
                        DatasetTestFixtures.labeledCsv()
                );

        Long datasetId =
                uploadLabeled(project.id()).dataset().id();

        entityManager.flush();

        entityManager.clear();

        PredictionRequest request =
                datasetService.buildPredictionRequest(datasetId);

        assertEquals(2, request.components().size());

        assertEquals(
                original.components(),
                request.components()
        );
    }

    @Test
    void shouldReuseIdenticalDataset() {

        ProjectResponse project = createProject();

        DatasetUploadResponse original =
                uploadLabeled(project.id());

        DatasetUploadResponse duplicate =
                uploadLabeled(project.id());

        assertFalse(original.duplicate());

        assertTrue(duplicate.duplicate());

        assertNotNull(original.dataset().id());

        assertEquals(
                original.dataset().id(),
                duplicate.dataset().id()
        );

        assertEquals(
                1,
                datasetRepository
                        .findByProject_IdOrderByCreatedAtDescIdDesc(
                                project.id()
                        )
                        .size()
        );

        assertEquals(
                2L,
                componentRepository.countByDataset_Id(
                        original.dataset().id()
                )
        );
    }


    @Test
    void shouldAllowIdenticalFileForDifferentVersions() {

        ProjectResponse project = createProject();

        DatasetUploadResponse first =
                uploadLabeled(project.id());

        DatasetUploadResponse second =
                datasetService.uploadDataset(
                        project.id(),
                        "Version Two Dataset",
                        "2.0",
                        DatasetTestFixtures.labeledCsv()
                );

        assertFalse(second.duplicate());

        assertNotEquals(
                first.dataset().id(),
                second.dataset().id()
        );

        assertEquals(
                first.dataset().content_sha256(),
                second.dataset().content_sha256()
        );
    }


    @Test
    void shouldStoreCorrectFileFingerprint() {

        ProjectResponse project = createProject();

        String expectedHash =
                FileHashUtil.calculateSha256(
                        DatasetTestFixtures.labeledCsv()
                );

        StoredDatasetResponse dataset =
                uploadLabeled(project.id()).dataset();

        assertEquals(64, dataset.content_sha256().length());

        assertEquals(
                expectedHash,
                dataset.content_sha256()
        );
    }


    @Test
    void shouldRejectInvalidCsvWithoutInsertingRecords() {

        ProjectResponse project = createProject();

        long datasetsBefore = datasetRepository.count();

        long componentsBefore = componentRepository.count();

        assertThrows(
                InvalidDatasetException.class,
                () -> datasetService.uploadDataset(
                        project.id(),
                        "Invalid Dataset",
                        "1.0",
                        DatasetTestFixtures.invalidCsv()
                )
        );

        assertEquals(
                datasetsBefore,
                datasetRepository.count()
        );

        assertEquals(
                componentsBefore,
                componentRepository.count()
        );
    }


    @Test
    void shouldPreserveCaseSensitiveComponentNames() {

        ProjectResponse project = createProject();

        DatasetUploadResponse response =
                datasetService.uploadDataset(
                        project.id(),
                        "Case Sensitive Dataset",
                        "1.0",
                        DatasetTestFixtures.caseSensitiveCsv()
                );

        entityManager.flush();

        entityManager.clear();

        List<StoredComponentResponse> components =
                datasetService.getDatasetComponents(
                        response.dataset().id()
                );

        assertEquals(2, components.size());

        assertEquals(
                "com.example.ClassA",
                components.get(0).component()
        );

        assertEquals(
                "com.example.Classa",
                components.get(1).component()
        );
    }
}