
package com.sdp.backend.integration;

import com.sdp.backend.dto.dataset.*;
import com.sdp.backend.dto.project.*;

import com.sdp.backend.service.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.sdp.backend.dto.ml.ComponentInput;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;

@SpringBootTest
@ActiveProfiles("test")
class DatasetTransactionIntegrationTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private DatasetPersistenceService datasetService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoSpyBean
    private CsvProcessingService csvProcessingService;

    private final List<Long> createdProjectIds =
            new ArrayList<>();

    @BeforeEach
    void verifyTestDatabase() {

        assertEquals(
                "software_defect_prediction_test",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()",
                        String.class
                )
        );
    }

    private Long createProject() {

        ProjectResponse project =
                projectService.createProject(
                        new CreateProjectRequest(
                                "Transaction Test " + UUID.randomUUID(),
                                "Transaction integration test"
                        )
                );

        createdProjectIds.add(project.id());

        return project.id();
    }

    @AfterEach
    void cleanup() {

        if (createdProjectIds.isEmpty()) {
            return;
        }

        assertEquals(
                "software_defect_prediction_test",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()",
                        String.class
                )
        );

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        transaction.executeWithoutResult(status -> {

            for (Long projectId : createdProjectIds) {

                jdbcTemplate.update(
                        """
                                DELETE FROM dataset_components
                                WHERE dataset_id IN (
                                    SELECT id FROM datasets
                                    WHERE project_id = ?
                                )
                                """,
                        projectId
                );

                jdbcTemplate.update(
                        "DELETE FROM datasets WHERE project_id = ?",
                        projectId
                );

                jdbcTemplate.update(
                        "DELETE FROM projects WHERE id = ?",
                        projectId
                );
            }
        });

        createdProjectIds.clear();
    }


    private long datasetCount(Long projectId) {

        return jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM datasets
                        WHERE project_id = ?
                        """,
                Long.class,
                projectId
        );
    }


    private long componentCount(Long projectId) {

        return jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM dataset_components c
                        JOIN datasets d ON c.dataset_id = d.id
                        WHERE d.project_id = ?
                        """,
                Long.class,
                projectId
        );
    }

    @Test
    void shouldCommitCompleteDataset() {

        Long projectId = createProject();

        DatasetUploadResponse response =
                datasetService.uploadDataset(
                        projectId,
                        "Commit Test",
                        "1.0",
                        DatasetTestFixtures.labeledCsv()
                );

        assertNotNull(response.dataset().id());

        assertEquals(1L, datasetCount(projectId));

        assertEquals(2L, componentCount(projectId));

        StoredDatasetResponse stored =
                datasetService.getDataset(
                        response.dataset().id()
                );

        assertEquals(2, stored.total_components());
    }

    @Test
    void shouldRollbackWhenComponentInsertFails() {

        Long projectId = createProject();

        ParsedDataset valid =
                csvProcessingService.parse(
                        DatasetTestFixtures.labeledCsv()
                );

        ComponentInput first =
                valid.components().get(0);

        // Deliberately create an invalid snapshot
        // containing the same component twice.

        ParsedDataset invalid = new ParsedDataset(

                "rollback-test.csv",

                List.of(first, first),

                Map.of()
        );

        doReturn(invalid)
                .when(csvProcessingService)
                .parse(any());

        assertThrows(
                DataIntegrityViolationException.class,
                () -> datasetService.uploadDataset(
                        projectId,
                        "Rollback Test",
                        "1.0",
                        DatasetTestFixtures.labeledCsv()
                )
        );

        assertEquals(0L, datasetCount(projectId));

        assertEquals(0L, componentCount(projectId));
    }

    @Test
    void shouldPreventConcurrentDuplicateUploads()
            throws Exception {

        Long projectId = createProject();

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch ready =
                new CountDownLatch(2);

        CountDownLatch start =
                new CountDownLatch(1);

        Callable<DatasetUploadResponse> uploadTask = () -> {

            ready.countDown();

            if (!start.await(10, TimeUnit.SECONDS)) {

                throw new IllegalStateException(
                        "Start signal was not received"
                );
            }

            return datasetService.uploadDataset(
                    projectId,
                    "Concurrent Upload",
                    "1.0",
                    DatasetTestFixtures.labeledCsv()
            );
        };

        try {

            Future<DatasetUploadResponse> first =
                    executor.submit(uploadTask);

            Future<DatasetUploadResponse> second =
                    executor.submit(uploadTask);

            assertTrue(
                    ready.await(10, TimeUnit.SECONDS)
            );

            start.countDown();

            DatasetUploadResponse result1 =
                    first.get(30, TimeUnit.SECONDS);

            DatasetUploadResponse result2 =
                    second.get(30, TimeUnit.SECONDS);

            assertNotNull(result1.dataset().id());

            assertEquals(
                    result1.dataset().id(),
                    result2.dataset().id()
            );

            assertNotEquals(
                    result1.duplicate(),
                    result2.duplicate()
            );

            assertEquals(1L, datasetCount(projectId));

            assertEquals(2L, componentCount(projectId));

        } finally {

            start.countDown();

            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(
                            30,
                            TimeUnit.SECONDS
                    )
            );
        }
    }

    @Test
    void shouldRejectDatasetWithNonexistentProject() {

        assertThrows(
                DataIntegrityViolationException.class,
                () -> jdbcTemplate.update(
                        """
                                INSERT INTO datasets (
                                    project_id,
                                    dataset_name,
                                    project_version,
                                    source_type,
                                    metric_schema_version,
                                    content_sha256,
                                    total_components,
                                    actual_labels_available,
                                    created_at
                                )
                                VALUES (?, ?, ?, ?, ?, ?, ?, ?, UTC_TIMESTAMP(6))
                                """,
                        Long.MAX_VALUE,
                        "Invalid Foreign Key",
                        "1.0",
                        "CSV_UPLOAD",
                        "promise-20-v1",
                        "a".repeat(64),
                        2,
                        false
                )
        );
    }
}