
package com.sdp.backend.integration;

import com.sdp.backend.client.MlServiceClient;

import com.sdp.backend.dto.analysis.*;
import com.sdp.backend.dto.model.*;
import com.sdp.backend.dto.project.CreateProjectRequest;

import com.sdp.backend.entity.AnalysisStatus;
import com.sdp.backend.exception.*;

import com.sdp.backend.repository.*;
import com.sdp.backend.service.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class AnalysisExecutionIntegrationTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private DatasetPersistenceService datasetService;

    @Autowired
    private ModelRegistryService modelRegistryService;

    @Autowired
    private AnalysisService analysisService;

    @Autowired
    private AnalysisTransactionService transactionService;

    @Autowired
    private AnalysisRunRepository analysisRepository;

    @Autowired
    private PredictionResultRepository predictionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoBean
    private MlServiceClient mlServiceClient;

    private Long projectId;

    private Long datasetId;

    private Long modelId;

    @BeforeEach
    void setup() {

        assertTestDatabase();

        projectId = projectService.createProject(

                new CreateProjectRequest(
                        "Analysis Test " + UUID.randomUUID(),
                        "Automated analysis integration test"
                )

        ).id();

        datasetId = datasetService.uploadDataset(

                projectId,

                "Synthetic Analysis Dataset",

                "1.0",

                DatasetTestFixtures.labeledCsv()

        ).dataset().id();

        DeployedModelInfo model =
                ModelAnalysisTestFixtures.model(

                        "test-" + UUID.randomUUID(),

                        "a".repeat(64),

                        "b".repeat(64),

                        0.40
                );

        when(mlServiceClient.getDeployedModelInfo())
                .thenReturn(model);

        modelId = modelRegistryService
                .synchronizeModel()
                .model()
                .id();
    }

    private void assertTestDatabase() {

        assertEquals(

                "software_defect_prediction_test",

                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()",
                        String.class
                )
        );
    }

    private void mockSuccessfulInference() {

        when(
                mlServiceClient.prioritizeVerified(
                        any(),
                        any()
                )
        ).thenReturn(
                ModelAnalysisTestFixtures
                        .validPrioritization()
        );
    }

    private AnalysisResponse executeSuccessfulAnalysis() {

        mockSuccessfulInference();

        return analysisService.executeAnalysis(
                datasetId,
                modelId
        );
    }

    private AnalysisResponse getOnlyAnalysis() {

        List<AnalysisResponse> history =
                analysisService.getDatasetAnalyses(
                        datasetId
                );

        assertEquals(1, history.size());

        return history.get(0);
    }

    @AfterEach
    void cleanup() {

        assertTestDatabase();

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        transaction.executeWithoutResult(status -> {

            if (projectId != null) {

                jdbcTemplate.update(
                        """
                        DELETE FROM prediction_results
                        WHERE analysis_id IN (
                            SELECT a.id
                            FROM analysis_runs a
                            JOIN datasets d
                              ON a.dataset_id = d.id
                            WHERE d.project_id = ?
                        )
                        """,
                        projectId
                );

                jdbcTemplate.update(
                        """
                        DELETE FROM analysis_runs
                        WHERE dataset_id IN (
                            SELECT id
                            FROM datasets
                            WHERE project_id = ?
                        )
                        """,
                        projectId
                );

                jdbcTemplate.update(
                        """
                        DELETE FROM dataset_components
                        WHERE dataset_id IN (
                            SELECT id
                            FROM datasets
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

            if (modelId != null) {

                jdbcTemplate.update(
                        "DELETE FROM ml_models WHERE id = ?",
                        modelId
                );
            }
        });
    }

    @Test
    void shouldPersistCompletedAnalysis() {

        AnalysisResponse result =
                executeSuccessfulAnalysis();

        assertNotNull(result.id());

        assertEquals(
                "COMPLETED",
                result.status()
        );

        assertEquals(datasetId, result.dataset_id());

        assertEquals(modelId, result.model_id());

        assertEquals(2, result.total_components());

        assertEquals(1, result.predicted_defective());

        assertEquals(1, result.predicted_non_defective());

        assertNotNull(result.completed_at());

        assertNotNull(result.execution_time_ms());

        assertNull(result.failure_reason());

        assertEquals(
                2L,
                predictionRepository.countByAnalysis_Id(
                        result.id()
                )
        );

        assertEquals(
                AnalysisStatus.COMPLETED,
                analysisRepository
                        .findById(result.id())
                        .orElseThrow()
                        .getStatus()
        );
    }


    @Test
    void shouldRetrievePredictionsInOriginalOrder() {

        AnalysisResponse result =
                executeSuccessfulAnalysis();

        List<StoredPredictionResponse> predictions =
                analysisService.getPredictions(
                        result.id()
                );

        assertEquals(2, predictions.size());

        assertEquals(
                "com.example.ClassA",
                predictions.get(0).component()
        );

        assertEquals(
                "com.example.ClassB",
                predictions.get(1).component()
        );

        assertEquals(
                0.20,
                predictions.get(0).defect_probability(),
                1e-12
        );

        assertEquals(
                0.85,
                predictions.get(1).defect_probability(),
                1e-12
        );

        assertEquals(
                0,
                predictions.get(0).actual_defect_label()
        );

        assertEquals(
                1,
                predictions.get(1).actual_defect_label()
        );
    }


    @Test
    void shouldRetrieveRankingsWithoutCallingMlService() {

        AnalysisResponse result =
                executeSuccessfulAnalysis();

        clearInvocations(mlServiceClient);

        List<StoredPredictionResponse> rankings =
                analysisService.getRankings(result.id());

        assertEquals(2, rankings.size());

        assertEquals(1, rankings.get(0).risk_rank());

        assertEquals(
                "com.example.ClassB",
                rankings.get(0).component()
        );

        assertEquals(2, rankings.get(1).risk_rank());

        assertEquals(
                "com.example.ClassA",
                rankings.get(1).component()
        );

        verifyNoInteractions(mlServiceClient);
    }

    @Test
    void shouldRecordFailureWhenMlServiceUnavailable() {

        when(
                mlServiceClient.prioritizeVerified(
                        any(),
                        any()
                )
        ).thenThrow(
                new ResourceAccessException(
                        "Connection refused"
                )
        );

        assertThrows(
                ResourceAccessException.class,
                () -> analysisService.executeAnalysis(
                        datasetId,
                        modelId
                )
        );

        AnalysisResponse failed = getOnlyAnalysis();

        assertEquals("FAILED", failed.status());

        assertEquals(
                "ML service unavailable",
                failed.failure_reason()
        );

        assertNotNull(failed.completed_at());

        assertNull(failed.predicted_defective());

        assertNull(failed.predicted_non_defective());

        assertEquals(
                0L,
                predictionRepository.countByAnalysis_Id(
                        failed.id()
                )
        );
    }


    @Test
    void shouldRecordFailureWhenMlServiceTimesOut() {

        when(
                mlServiceClient.prioritizeVerified(
                        any(),
                        any()
                )
        ).thenThrow(

                new ResourceAccessException(
                        "Read timed out",
                        new SocketTimeoutException(
                                "Simulated timeout"
                        )
                )
        );

        assertThrows(
                ResourceAccessException.class,
                () -> analysisService.executeAnalysis(
                        datasetId,
                        modelId
                )
        );

        AnalysisResponse failed = getOnlyAnalysis();

        assertEquals("FAILED", failed.status());

        assertEquals(
                "ML service request timed out",
                failed.failure_reason()
        );

        assertEquals(
                0L,
                predictionRepository.countByAnalysis_Id(
                        failed.id()
                )
        );
    }

    private void assertRejectedResponse(
            VerifiedPrioritizationResponse response
    ) {

        when(
                mlServiceClient.prioritizeVerified(
                        any(),
                        any()
                )
        ).thenReturn(response);

        assertThrows(
                RestClientException.class,
                () -> analysisService.executeAnalysis(
                        datasetId,
                        modelId
                )
        );

        AnalysisResponse failed = getOnlyAnalysis();

        assertEquals("FAILED", failed.status());

        assertEquals(
                0L,
                predictionRepository.countByAnalysis_Id(
                        failed.id()
                )
        );
    }

    @Test
    void shouldRejectMissingComponentPrediction() {

        VerifiedPrioritizationResponse incomplete =
                new VerifiedPrioritizationResponse(

                        "Random Forest",

                        0.40,

                        2,

                        1,

                        1,

                        List.of(
                                new VerifiedPrioritizationResult(
                                        "com.example.ClassB",
                                        0.85,
                                        1,
                                        "Defective",
                                        1
                                )
                        )
                );

        assertRejectedResponse(incomplete);
    }


    @Test
    void shouldRejectDuplicateComponentPredictions() {

        VerifiedPrioritizationResponse duplicate =
                new VerifiedPrioritizationResponse(

                        "Random Forest",

                        0.40,

                        2,

                        2,

                        0,

                        List.of(

                                new VerifiedPrioritizationResult(
                                        "com.example.ClassB",
                                        0.85,
                                        1,
                                        "Defective",
                                        1
                                ),

                                new VerifiedPrioritizationResult(
                                        "com.example.ClassB",
                                        0.75,
                                        1,
                                        "Defective",
                                        2
                                )
                        )
                );

        assertRejectedResponse(duplicate);
    }


    @Test
    void shouldRejectIncorrectClassification() {

        VerifiedPrioritizationResponse invalid =
                new VerifiedPrioritizationResponse(

                        "Random Forest",

                        0.40,

                        2,

                        0,

                        2,

                        List.of(

                                new VerifiedPrioritizationResult(
                                        "com.example.ClassB",
                                        0.85,
                                        0,
                                        "Non-defective",
                                        1
                                ),

                                new VerifiedPrioritizationResult(
                                        "com.example.ClassA",
                                        0.20,
                                        0,
                                        "Non-defective",
                                        2
                                )
                        )
                );

        assertRejectedResponse(invalid);
    }


    @Test
    void shouldRejectNonDescendingRiskScores() {

        VerifiedPrioritizationResponse invalid =
                new VerifiedPrioritizationResponse(

                        "Random Forest",

                        0.40,

                        2,

                        1,

                        1,

                        List.of(

                                new VerifiedPrioritizationResult(
                                        "com.example.ClassA",
                                        0.20,
                                        0,
                                        "Non-defective",
                                        1
                                ),

                                new VerifiedPrioritizationResult(
                                        "com.example.ClassB",
                                        0.85,
                                        1,
                                        "Defective",
                                        2
                                )
                        )
                );

        assertRejectedResponse(invalid);
    }

    @Test
    void shouldRollbackPredictionCompletionTransaction() {

        AnalysisExecutionContext context =
                transactionService.startAnalysis(
                        datasetId,
                        modelId
                );

        Long analysisId = context.analysisId();

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        assertThrows(
                IllegalStateException.class,

                () -> transaction.executeWithoutResult(status -> {

                    transactionService.completeAnalysis(

                            analysisId,

                            ModelAnalysisTestFixtures
                                    .validPrioritization(),

                            100L
                    );

                    assertEquals(
                            2L,
                            predictionRepository
                                    .countByAnalysis_Id(
                                            analysisId
                                    )
                    );

                    // Force rollback after SQL insertion
                    // and analysis status update.

                    throw new IllegalStateException(
                            "Simulated transaction failure"
                    );
                })
        );

        AnalysisResponse stored =
                analysisService.getAnalysis(analysisId);

        assertEquals("RUNNING", stored.status());

        assertNull(stored.predicted_defective());

        assertEquals(
                0L,
                predictionRepository.countByAnalysis_Id(
                        analysisId
                )
        );

        transactionService.failAnalysis(
                analysisId,
                "Simulated transaction failure",
                100L
        );

        assertEquals(
                "FAILED",
                analysisService
                        .getAnalysis(analysisId)
                        .status()
        );
    }

    @Test
    void shouldRejectCompletingAnAlreadyCompletedAnalysis() {

        AnalysisResponse completed =
                executeSuccessfulAnalysis();

        assertThrows(
                ResourceConflictException.class,

                () -> transactionService.completeAnalysis(

                        completed.id(),

                        ModelAnalysisTestFixtures
                                .validPrioritization(),

                        100L
                )
        );

        assertEquals(
                2L,
                predictionRepository.countByAnalysis_Id(
                        completed.id()
                )
        );

        assertEquals(
                "COMPLETED",
                analysisService
                        .getAnalysis(completed.id())
                        .status()
        );
    }

    @Test
    void shouldCreateNewAnalysisWhenRetryingAfterFailure() {

        when(
                mlServiceClient.prioritizeVerified(
                        any(),
                        any()
                )
        ).thenThrow(
                new ResourceAccessException(
                        "Connection refused"
                )
        ).thenReturn(
                ModelAnalysisTestFixtures
                        .validPrioritization()
        );

        assertThrows(
                ResourceAccessException.class,

                () -> analysisService.executeAnalysis(
                        datasetId,
                        modelId
                )
        );

        AnalysisResponse failed =
                getOnlyAnalysis();

        AnalysisResponse retried =
                analysisService.executeAnalysis(
                        datasetId,
                        modelId
                );

        assertNotEquals(
                failed.id(),
                retried.id()
        );

        assertEquals(
                "COMPLETED",
                retried.status()
        );

        assertEquals(
                "FAILED",
                analysisService
                        .getAnalysis(failed.id())
                        .status()
        );

        assertEquals(
                0L,
                predictionRepository.countByAnalysis_Id(
                        failed.id()
                )
        );

        assertEquals(
                2L,
                predictionRepository.countByAnalysis_Id(
                        retried.id()
                )
        );

        assertEquals(
                2,
                analysisService
                        .getDatasetAnalyses(datasetId)
                        .size()
        );
    }
}