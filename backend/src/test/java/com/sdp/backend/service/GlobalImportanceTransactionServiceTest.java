package com.sdp.backend.service;

import com.sdp.backend.dto.explanation.*;
import com.sdp.backend.dto.ml.SoftwareMetrics;

import com.sdp.backend.entity.*;

import com.sdp.backend.exception.ResourceConflictException;
import com.sdp.backend.exception.ResourceNotFoundException;

import com.sdp.backend.repository.*;

import com.sdp.backend.util.MetricSchema;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class GlobalImportanceTransactionServiceTest {

    @Autowired
    private GlobalImportanceTransactionService service;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DatasetRepository datasetRepository;

    @Autowired
    private DatasetComponentRepository componentRepository;

    @Autowired
    private MlModelRepository modelRepository;

    @Autowired
    private AnalysisRunRepository analysisRepository;

    @Autowired
    private PredictionResultRepository predictionRepository;

    @Autowired
    private GlobalFeatureImportanceRepository importanceRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate transactionTemplate;

    private Long projectId;

    private Long datasetId;

    private Long modelId;

    private Long analysisId;

    @BeforeEach
    void setUp() {

        // Safety: never execute these fixtures
        // against the development database.

        String database = jdbcTemplate.queryForObject(
                "SELECT DATABASE()",
                String.class
        );

        assertEquals(
                "software_defect_prediction_test",
                database,
                "Integration tests must use the test database"
        );

        transactionTemplate =
                new TransactionTemplate(transactionManager);

        transactionTemplate.executeWithoutResult(status -> {

            String suffix =
                    UUID.randomUUID().toString();

            Project project =
                    projectRepository.saveAndFlush(

                            new Project(
                                    "GlobalImportance-" + suffix,
                                    "Global importance integration test"
                            )
                    );

            projectId = project.getId();

            MlModel model =
                    modelRepository.saveAndFlush(

                            new MlModel(

                                    "rf-test-" + suffix,

                                    "Random Forest",

                                    MlAlgorithm.RANDOM_FOREST,

                                    "1.0.0",

                                    "ant-1.7",

                                    MetricSchema.FEATURE_COUNT,

                                    0.40,

                                    MetricSchema.VERSION,

                                    "test-model.joblib",

                                    suffix.replace("-", "")
                                            .repeat(2),

                                    "b".repeat(64)
                            )
                    );

            modelId = model.getId();

            Dataset dataset =
                    datasetRepository.saveAndFlush(

                            new Dataset(

                                    project,

                                    "Global Importance Dataset",

                                    "1.0",

                                    SourceType.CSV_UPLOAD,

                                    "global-test.csv",

                                    MetricSchema.VERSION,

                                    suffix.replace("-", "")
                                            .repeat(2),

                                    2,

                                    true,

                                    1,

                                    1
                            )
                    );

            datasetId = dataset.getId();

            DatasetComponent componentA =
                    componentRepository.saveAndFlush(

                            new DatasetComponent(

                                    dataset,

                                    "com.example.ClassA",

                                    1,

                                    createMetrics(106.0),

                                    0
                            )
                    );

            DatasetComponent componentB =
                    componentRepository.saveAndFlush(

                            new DatasetComponent(

                                    dataset,

                                    "com.example.ClassB",

                                    2,

                                    createMetrics(250.0),

                                    1
                            )
                    );

            AnalysisRun analysis =
                    analysisRepository.saveAndFlush(

                            new AnalysisRun(
                                    dataset,
                                    model
                            )
                    );

            analysisId = analysis.getId();

            predictionRepository.saveAllAndFlush(

                    List.of(

                            new PredictionResult(
                                    analysis,
                                    componentA,
                                    0.20,
                                    0,
                                    2
                            ),

                            new PredictionResult(
                                    analysis,
                                    componentB,
                                    0.75,
                                    1,
                                    1
                            )
                    )
            );

            analysis.markCompleted(
                    1,
                    1,
                    100L
            );

            analysisRepository.saveAndFlush(analysis);
        });
    }

    private SoftwareMetrics createMetrics(double loc) {

        return new SoftwareMetrics(

                3.0, 1.0, 0.0, 10.0, 18.0,

                3.0, 1.0, 9.0, 1.0, 1.1,

                loc, 0.0, 0.0, 0.0, 0.44,

                0.0, 0.0, 32.6, 1.0, 0.66
        );
    }

    private VerifiedGlobalImportance validResponse() {

        List<VerifiedGlobalFeatureImportance> items =
                new ArrayList<>();

        for (int i = 0;
             i < MetricSchema.FEATURE_COUNT;
             i++) {

            items.add(

                    new VerifiedGlobalFeatureImportance(

                            i + 1,

                            MetricSchema.FEATURES.get(i),

                            (20 - i) / 1000.0
                    )
            );
        }

        return new VerifiedGlobalImportance(

                new ExplanationMetadata(

                        "TreeExplainer",

                        "0.54.1",

                        "PROBABILITY",

                        "shap-probability-v1"
                ),

                new VerifiedGlobalImportanceResponse(

                        "Random Forest",

                        "ant-1.7",

                        2,

                        20,

                        "Mean Absolute SHAP",

                        List.copyOf(items)
                )
        );
    }

    private long countImportance() {

        return importanceRepository
                .countByAnalysis_Id(analysisId);
    }@AfterEach
    void cleanUp() {

        if (transactionTemplate == null) {
            return;
        }

        transactionTemplate.executeWithoutResult(status -> {

            if (analysisId != null) {

                jdbcTemplate.update(
                        """
                        DELETE FROM global_feature_importance
                        WHERE analysis_id = ?
                        """,
                        analysisId
                );

                jdbcTemplate.update(
                        """
                        DELETE FROM prediction_results
                        WHERE analysis_id = ?
                        """,
                        analysisId
                );

                jdbcTemplate.update(
                        """
                        DELETE FROM analysis_runs
                        WHERE id = ?
                        """,
                        analysisId
                );
            }

            if (datasetId != null) {

                jdbcTemplate.update(
                        """
                        DELETE FROM dataset_components
                        WHERE dataset_id = ?
                        """,
                        datasetId
                );

                jdbcTemplate.update(
                        """
                        DELETE FROM datasets
                        WHERE id = ?
                        """,
                        datasetId
                );
            }

            if (modelId != null) {

                jdbcTemplate.update(
                        """
                        DELETE FROM ml_models
                        WHERE id = ?
                        """,
                        modelId
                );
            }

            if (projectId != null) {

                jdbcTemplate.update(
                        """
                        DELETE FROM projects
                        WHERE id = ?
                        """,
                        projectId
                );
            }
        });
    }@Test
    void shouldPrepareCompleteHistoricalRequest() {

        GlobalImportanceExecutionContext context =
                service.prepareGlobalImportance(analysisId);

        assertNotNull(context);

        assertNull(context.cachedImportance());

        assertEquals(
                analysisId,
                context.analysisId()
        );

        assertEquals(
                datasetId,
                context.datasetId()
        );

        assertEquals(
                modelId,
                context.modelId()
        );

        assertEquals(
                2,
                context.request().components().size()
        );

        assertEquals(
                "com.example.ClassA",
                context.request().components()
                        .get(0)
                        .component()
        );

        assertEquals(
                106.0,
                context.request().components()
                        .get(0)
                        .metrics()
                        .loc(),
                1e-12
        );

        assertEquals(
                250.0,
                context.request().components()
                        .get(1)
                        .metrics()
                        .loc(),
                1e-12
        );

        assertEquals(0L, countImportance());
    }@Test
    void shouldPersistAllTwentyImportanceRecords() {

        GlobalImportanceExecutionContext context =
                service.prepareGlobalImportance(analysisId);

        GlobalImportanceGenerationResponse result =
                service.saveOrReuseGlobalImportance(
                        context,
                        validResponse()
                );

        assertTrue(result.newly_generated());

        assertEquals(
                20L,
                countImportance()
        );

        StoredGlobalImportanceResponse stored =
                result.global_importance();

        assertEquals(
                analysisId,
                stored.analysis_id()
        );

        assertEquals(
                2,
                stored.total_components()
        );

        assertEquals(
                20,
                stored.number_of_features()
        );

        assertEquals(
                "PROBABILITY",
                stored.output_space()
        );

        assertEquals(
                "Mean Absolute SHAP",
                stored.importance_method()
        );

        assertEquals(
                20,
                stored.feature_importance().size()
        );

        for (int i = 0; i < 20; i++) {

            StoredGlobalFeatureImportance item =
                    stored.feature_importance().get(i);

            assertNotNull(item.importance_id());

            assertNotNull(item.created_at());

            assertEquals(
                    i + 1,
                    item.rank()
            );

            assertEquals(
                    MetricSchema.FEATURES.get(i),
                    item.feature()
            );

            assertEquals(
                    (20 - i) / 1000.0,
                    item.mean_absolute_shap(),
                    1e-12
            );
        }
    }@Test
    void shouldRetrievePersistedGlobalImportance() {

        GlobalImportanceExecutionContext context =
                service.prepareGlobalImportance(analysisId);

        service.saveOrReuseGlobalImportance(
                context,
                validResponse()
        );

        StoredGlobalImportanceResponse first =
                service.getCachedGlobalImportance(analysisId);

        StoredGlobalImportanceResponse second =
                service.getCachedGlobalImportance(analysisId);

        assertEquals(first, second);

        assertEquals(
                20L,
                countImportance()
        );
    }@Test
    void shouldReuseCacheWithoutInsertingDuplicates() {

        GlobalImportanceExecutionContext context =
                service.prepareGlobalImportance(analysisId);

        GlobalImportanceGenerationResponse first =
                service.saveOrReuseGlobalImportance(
                        context,
                        validResponse()
                );

        GlobalImportanceGenerationResponse second =
                service.saveOrReuseGlobalImportance(
                        context,
                        validResponse()
                );

        assertTrue(first.newly_generated());

        assertFalse(second.newly_generated());

        StoredGlobalImportanceResponse stored =
                service.getCachedGlobalImportance(analysisId);
        assertEquals(
                first.global_importance(),
                stored,
                "Initial generation response must exactly match "
                        + "the persisted global importance"
        );
        assertEquals(
                first.global_importance(),
                second.global_importance(),
                "Repeated generation must return identical "
                        + "global importance records"
        );

        assertEquals(
                first.global_importance()
                        .feature_importance()
                        .stream()
                        .map(StoredGlobalFeatureImportance::importance_id)
                        .toList(),

                stored.feature_importance()
                        .stream()
                        .map(StoredGlobalFeatureImportance::importance_id)
                        .toList()
        );

        assertEquals(
                stored,
                second.global_importance()
        );

        assertEquals(
                20L,
                countImportance()
        );
    }@Test
    void shouldPrepareCachedImportanceWithoutNewRequest() {

        GlobalImportanceExecutionContext first =
                service.prepareGlobalImportance(analysisId);

        service.saveOrReuseGlobalImportance(
                first,
                validResponse()
        );

        GlobalImportanceExecutionContext cached =
                service.prepareGlobalImportance(analysisId);

        assertNotNull(cached.cachedImportance());

        assertNull(cached.request());

        assertNull(cached.modelIdentity());

        assertEquals(
                20L,
                countImportance()
        );
    }@Test
    void shouldNotPersistInvalidMlResponse() {

        GlobalImportanceExecutionContext context =
                service.prepareGlobalImportance(analysisId);

        VerifiedGlobalImportance valid =
                validResponse();

        List<VerifiedGlobalFeatureImportance> invalidItems =
                new ArrayList<>(
                        valid.response().feature_importance()
                );

        invalidItems.remove(19);

        VerifiedGlobalImportance invalid =
                new VerifiedGlobalImportance(

                        valid.metadata(),

                        new VerifiedGlobalImportanceResponse(

                                "Random Forest",

                                "ant-1.7",

                                2,

                                20,

                                "Mean Absolute SHAP",

                                invalidItems
                        )
                );

        assertThrows(

                RestClientException.class,

                () -> service.saveOrReuseGlobalImportance(
                        context,
                        invalid
                )
        );

        assertEquals(
                0L,
                countImportance()
        );

        assertEquals(
                2L,
                predictionRepository
                        .countByAnalysis_Id(analysisId)
        );

        AnalysisRun analysis =
                analysisRepository.findById(analysisId)
                        .orElseThrow();

        assertEquals(
                AnalysisStatus.COMPLETED,
                analysis.getStatus()
        );
    }@Test
    void shouldRejectMissingCache() {

        assertThrows(

                ResourceNotFoundException.class,

                () -> service.getCachedGlobalImportance(
                        analysisId
                )
        );

        assertEquals(0L, countImportance());
    }@Test
    void shouldRejectMissingAnalysis() {

        assertThrows(

                ResourceNotFoundException.class,

                () -> service.prepareGlobalImportance(
                        Long.MAX_VALUE
                )
        );
    }@Test
    void shouldRejectIncompleteAnalysis() {

        Long runningAnalysisId =
                transactionTemplate.execute(status -> {

                    Dataset dataset =
                            datasetRepository
                                    .findById(datasetId)
                                    .orElseThrow();

                    MlModel model =
                            modelRepository
                                    .findById(modelId)
                                    .orElseThrow();

                    AnalysisRun running =
                            analysisRepository.saveAndFlush(

                                    new AnalysisRun(
                                            dataset,
                                            model
                                    )
                            );

                    return running.getId();
                });

        try {

            assertThrows(

                    ResourceConflictException.class,

                    () -> service.prepareGlobalImportance(
                            runningAnalysisId
                    )
            );

            assertEquals(

                    0L,

                    importanceRepository
                            .countByAnalysis_Id(
                                    runningAnalysisId
                            )
            );

        } finally {

            jdbcTemplate.update(

                    "DELETE FROM analysis_runs WHERE id = ?",

                    runningAnalysisId
            );
        }
    }@Test
    void shouldRejectChangedHistoricalMetrics() {

        GlobalImportanceExecutionContext context =
                service.prepareGlobalImportance(analysisId);

        jdbcTemplate.update(

                """
                UPDATE dataset_components
                SET loc = loc + 100
                WHERE dataset_id = ?
                  AND component_name = ?
                """,

                datasetId,

                "com.example.ClassA"
        );

        assertThrows(

                ResourceConflictException.class,

                () -> service.saveOrReuseGlobalImportance(

                        context,

                        validResponse()
                )
        );

        assertEquals(0L, countImportance());
    }@Test
    void shouldRejectPartialCache() {

        transactionTemplate.executeWithoutResult(status -> {

            AnalysisRun analysis =
                    analysisRepository
                            .findById(analysisId)
                            .orElseThrow();

            importanceRepository.saveAndFlush(

                    new GlobalFeatureImportance(

                            analysis,

                            "loc",

                            0.05,

                            1,

                            "Mean Absolute SHAP",

                            ExplanationOutputSpace.PROBABILITY,

                            "TreeExplainer",

                            "0.54.1",

                            "shap-probability-v1",

                            2
                    )
            );
        });

        assertEquals(
                1L,
                countImportance()
        );

        assertThrows(

                IllegalStateException.class,

                () -> service.getCachedGlobalImportance(
                        analysisId
                )
        );

        assertThrows(

                IllegalStateException.class,

                () -> service.prepareGlobalImportance(
                        analysisId
                )
        );

        assertEquals(
                1L,
                countImportance()
        );
    }@Test
    void shouldRollbackAllImportanceRecordsAfterFailure() {

        GlobalImportanceExecutionContext context =
                service.prepareGlobalImportance(analysisId);

        TransactionTemplate rollbackTransaction =
                new TransactionTemplate(transactionManager);

        rollbackTransaction.setIsolationLevel(

                org.springframework.transaction
                        .TransactionDefinition
                        .ISOLATION_READ_COMMITTED
        );

        assertThrows(

                IllegalStateException.class,

                () -> rollbackTransaction
                        .executeWithoutResult(status -> {

                            GlobalImportanceGenerationResponse result =
                                    service
                                            .saveOrReuseGlobalImportance(

                                                    context,

                                                    validResponse()
                                            );

                            assertTrue(
                                    result.newly_generated()
                            );

                            assertEquals(

                                    20L,

                                    countImportance()
                            );

                            // Force rollback after successful
                            // database insertion and flush.

                            throw new IllegalStateException(

                                    "Simulated transaction failure"
                            );
                        })
        );

        assertEquals(

                0L,

                countImportance()
        );

        assertThrows(

                ResourceNotFoundException.class,

                () -> service.getCachedGlobalImportance(
                        analysisId
                )
        );

        assertEquals(

                2L,

                predictionRepository
                        .countByAnalysis_Id(analysisId)
        );
    }@Test
    void shouldPersistOnlyOneCacheDuringConcurrentRequests()
            throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch ready =
                new CountDownLatch(2);

        CountDownLatch start =
                new CountDownLatch(1);

        try {

            Callable<GlobalImportanceGenerationResponse> task =
                    () -> {

                        // Both threads must observe an empty cache.

                        GlobalImportanceExecutionContext context =
                                service.prepareGlobalImportance(
                                        analysisId
                                );

                        assertNull(
                                context.cachedImportance()
                        );

                        ready.countDown();

                        if (!start.await(
                                10,
                                TimeUnit.SECONDS
                        )) {

                            throw new IllegalStateException(
                                    "Concurrent start timed out"
                            );
                        }

                        // Each worker calls the Spring proxy
                        // and receives its own transaction.

                        return service.saveOrReuseGlobalImportance(

                                context,

                                validResponse()
                        );
                    };

            Future<GlobalImportanceGenerationResponse> futureA =
                    executor.submit(task);

            Future<GlobalImportanceGenerationResponse> futureB =
                    executor.submit(task);

            assertTrue(

                    ready.await(
                            10,
                            TimeUnit.SECONDS
                    ),

                    "Both requests must prepare before insertion"
            );

            start.countDown();

            GlobalImportanceGenerationResponse resultA =
                    futureA.get(
                            30,
                            TimeUnit.SECONDS
                    );

            GlobalImportanceGenerationResponse resultB =
                    futureB.get(
                            30,
                            TimeUnit.SECONDS
                    );

            int newlyGeneratedCount =

                    (resultA.newly_generated() ? 1 : 0)

                            +

                            (resultB.newly_generated() ? 1 : 0);

            assertEquals(

                    1,

                    newlyGeneratedCount,

                    "Only one request should insert the cache"
            );

            assertEquals(

                    20L,

                    countImportance(),

                    "Concurrent insertion must not duplicate records"
            );

            List<Long> idsA =
                    resultA.global_importance()
                            .feature_importance()
                            .stream()
                            .map(
                                    StoredGlobalFeatureImportance
                                            ::importance_id
                            )
                            .toList();

            List<Long> idsB =
                    resultB.global_importance()
                            .feature_importance()
                            .stream()
                            .map(
                                    StoredGlobalFeatureImportance
                                            ::importance_id
                            )
                            .toList();

            assertEquals(
                    idsA,
                    idsB
            );

            StoredGlobalImportanceResponse cached =
                    service.getCachedGlobalImportance(
                            analysisId
                    );

            assertEquals(
                    20,
                    cached.feature_importance().size()
            );

        } finally {

            start.countDown();

            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(
                            10,
                            TimeUnit.SECONDS
                    )
            );
        }
    }private void insertImportance(
            String feature,
            int rank
    ) {

        jdbcTemplate.update(

                """
                INSERT INTO global_feature_importance (
    
                    analysis_id,
    
                    feature_name,
    
                    mean_absolute_shap,
    
                    importance_rank,
    
                    importance_method,
    
                    output_space,
    
                    explainer_method,
    
                    explainer_version,
    
                    explanation_schema_version,
    
                    evaluated_components,
    
                    created_at
    
                ) VALUES (
                    ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, UTC_TIMESTAMP(6)
                )
                """,

                analysisId,

                feature,

                0.05,

                rank,

                "Mean Absolute SHAP",

                "PROBABILITY",

                "TreeExplainer",

                "0.54.1",

                "shap-probability-v1",

                2
        );
    }@Test
    void shouldRejectDuplicateFeatureAtDatabaseLevel() {

        insertImportance("loc", 1);

        assertThrows(

                DataIntegrityViolationException.class,

                () -> insertImportance("loc", 2)
        );

        assertEquals(
                1L,
                countImportance()
        );
    }@Test
    void shouldRejectDuplicateRankAtDatabaseLevel() {

        insertImportance("loc", 1);

        assertThrows(

                DataIntegrityViolationException.class,

                () -> insertImportance("rfc", 1)
        );

        assertEquals(
                1L,
                countImportance()
        );
    }

    @Test
    void shouldPreserveTimestampPrecisionAcrossTransactions() {

        GlobalImportanceExecutionContext context =
                service.prepareGlobalImportance(analysisId);

        GlobalImportanceGenerationResponse generated =
                service.saveOrReuseGlobalImportance(
                        context,
                        validResponse()
                );

        StoredGlobalImportanceResponse retrieved =
                service.getCachedGlobalImportance(
                        analysisId
                );

        assertEquals(
                generated.global_importance(),
                retrieved
        );

        for (StoredGlobalFeatureImportance item
                : retrieved.feature_importance()) {

            assertEquals(
                    0,
                    item.created_at().getNano() % 1000,
                    "Timestamp must use microsecond precision"
            );
        }
    }
}