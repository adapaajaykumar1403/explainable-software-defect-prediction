package com.sdp.backend.service;

import com.sdp.backend.dto.analysis.ModelIdentity;
import com.sdp.backend.dto.explanation.*;

import com.sdp.backend.dto.ml.ComponentInput;
import com.sdp.backend.dto.ml.PredictionRequest;

import com.sdp.backend.entity.*;

import com.sdp.backend.exception.ResourceConflictException;
import com.sdp.backend.exception.ResourceNotFoundException;

import com.sdp.backend.repository.*;

import com.sdp.backend.util.GlobalImportanceValidator;
import com.sdp.backend.util.MetricSchema;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class GlobalImportanceTransactionService {

    private final AnalysisRunRepository
            analysisRepository;

    private final DatasetComponentRepository
            componentRepository;

    private final PredictionResultRepository
            predictionRepository;

    private final GlobalFeatureImportanceRepository
            importanceRepository;

    public GlobalImportanceTransactionService(
            AnalysisRunRepository analysisRepository,

            DatasetComponentRepository componentRepository,

            PredictionResultRepository predictionRepository,

            GlobalFeatureImportanceRepository importanceRepository
    ) {

        this.analysisRepository = analysisRepository;

        this.componentRepository = componentRepository;

        this.predictionRepository = predictionRepository;

        this.importanceRepository = importanceRepository;
    }

    // Transaction 1: Read cache or prepare original inputs.

    @Transactional(readOnly = true)
    public GlobalImportanceExecutionContext
    prepareGlobalImportance(Long analysisId) {

        AnalysisRun analysis =
                findCompletedAnalysis(analysisId);

        List<GlobalFeatureImportance> existing =
                loadCachedRecords(analysisId);

        if (!existing.isEmpty()) {

            return new GlobalImportanceExecutionContext(

                    analysisId,

                    analysis.getDataset().getId(),

                    analysis.getModel().getId(),

                    analysis.getDataset().getContentSha256(),

                    analysis.getClassificationThreshold(),

                    null,

                    null,

                    toResponse(analysis, existing)
            );
        }

        PredictionRequest request =
                buildHistoricalRequest(analysis);

        return new GlobalImportanceExecutionContext(

                analysisId,

                analysis.getDataset().getId(),

                analysis.getModel().getId(),

                analysis.getDataset().getContentSha256(),

                analysis.getClassificationThreshold(),

                modelIdentity(analysis),

                request,

                null
        );
    }

    // Transaction 2: Lock, validate and persist atomically.

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public GlobalImportanceGenerationResponse
    saveOrReuseGlobalImportance(

            GlobalImportanceExecutionContext context,

            VerifiedGlobalImportance verified

    ) {

        Long analysisId = context.analysisId();

        AnalysisRun analysis =
                analysisRepository
                        .findByIdForUpdate(analysisId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Analysis not found: "
                                                + analysisId
                                )
                        );

        requireCompleted(analysis);

        // Another request may have generated the cache.

        List<GlobalFeatureImportance> existing =
                loadCachedRecords(analysisId);

        if (!existing.isEmpty()) {

            return new GlobalImportanceGenerationResponse(

                    false,

                    "Existing cached global importance returned",

                    toResponse(analysis, existing)
            );
        }

        // Confirm the original input and historical identity.

        validateExecutionContext(analysis, context);

        // Independently validate the ML response.

        GlobalImportanceValidator.validate(
                analysis,
                verified
        );

        ExplanationMetadata metadata =
                verified.metadata();

        VerifiedGlobalImportanceResponse response =
                verified.response();

        List<GlobalFeatureImportance> records =
                new ArrayList<>(
                        MetricSchema.FEATURE_COUNT
                );

        for (VerifiedGlobalFeatureImportance item
                : response.feature_importance()) {

            records.add(

                    new GlobalFeatureImportance(

                            analysis,

                            item.feature(),

                            item.mean_absolute_shap(),

                            item.rank(),

                            response.importance_method(),

                            ExplanationOutputSpace.valueOf(
                                    metadata.outputSpace()
                            ),

                            metadata.explainerMethod(),

                            metadata.explainerVersion(),

                            metadata.explanationSchemaVersion(),

                            response.total_components()
                    )
            );
        }

        importanceRepository.saveAllAndFlush(records);

        List<GlobalFeatureImportance> persisted =
                loadCachedRecords(analysisId);

        return new GlobalImportanceGenerationResponse(

                true,

                "Global feature importance generated and stored",

                toResponse(analysis, persisted)
        );
    }

    // GET: Database-only operation.

    @Transactional(readOnly = true)
    public StoredGlobalImportanceResponse
    getCachedGlobalImportance(Long analysisId) {

        AnalysisRun analysis =
                findCompletedAnalysis(analysisId);

        List<GlobalFeatureImportance> existing =
                loadCachedRecords(analysisId);

        if (existing.isEmpty()) {

            throw new ResourceNotFoundException(

                    "Cached global importance not found "
                            + "for analysis: "
                            + analysisId
            );
        }

        return toResponse(analysis, existing);
    }

    private AnalysisRun findCompletedAnalysis(
            Long analysisId
    ) {

        AnalysisRun analysis =
                analysisRepository
                        .findById(analysisId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Analysis not found: "
                                                + analysisId
                                )
                        );

        requireCompleted(analysis);

        return analysis;
    }

    private void requireCompleted(
            AnalysisRun analysis
    ) {

        if (analysis.getStatus()
                != AnalysisStatus.COMPLETED) {

            throw new ResourceConflictException(

                    "Global importance requires "
                            + "a completed analysis"
            );
        }
    }

    private ModelIdentity modelIdentity(
            AnalysisRun analysis
    ) {

        MlModel model = analysis.getModel();

        return new ModelIdentity(

                model.getModelKey(),

                model.getModelVersion(),

                model.getArtifactSha256(),

                model.getConfigSha256()
        );
    }

    private List<GlobalFeatureImportance>
    loadCachedRecords(Long analysisId) {

        return importanceRepository
                .findByAnalysis_IdOrderByImportanceRankAsc(
                        analysisId
                );
    }

    private PredictionRequest buildHistoricalRequest(
            AnalysisRun analysis
    ) {

        Long datasetId =
                analysis.getDataset().getId();

        int expectedCount =
                analysis.getTotalComponents();

        if (expectedCount <= 0
                || expectedCount > 1000) {

            throw new ResourceConflictException(

                    "Unsupported number of analysis components"
            );
        }

        if (analysis.getDataset().getTotalComponents()
                != expectedCount) {

            throw new IllegalStateException(

                    "Stored dataset component count mismatch"
            );
        }

        if (!MetricSchema.VERSION.equals(
                analysis.getDataset().getMetricSchemaVersion()
        ) || !MetricSchema.VERSION.equals(
                analysis.getModel().getMetricSchemaVersion()
        )) {

            throw new ResourceConflictException(

                    "Unsupported historical metric schema"
            );
        }

        List<DatasetComponent> components =
                componentRepository
                        .findByDataset_IdOrderByComponentOrderAsc(
                                datasetId
                        );

        List<PredictionResult> predictions =
                predictionRepository
                        .findByAnalysis_IdOrderByComponent_ComponentOrderAsc(
                                analysis.getId()
                        );

        if (components.size() != expectedCount
                || predictions.size() != expectedCount) {

            throw new IllegalStateException(

                    "Incomplete historical analysis components"
            );
        }

        Set<Long> seenComponentIds =
                new HashSet<>();

        List<ComponentInput> inputs =
                new ArrayList<>(expectedCount);

        for (int i = 0; i < expectedCount; i++) {

            DatasetComponent component =
                    components.get(i);

            PredictionResult prediction =
                    predictions.get(i);

            if (!Objects.equals(
                    component.getId(),
                    prediction.getComponent().getId()
            )) {

                throw new IllegalStateException(

                        "Historical prediction component mismatch"
                );
            }

            if (!Objects.equals(
                    datasetId,
                    component.getDataset().getId()
            ) || !Objects.equals(
                    datasetId,
                    prediction.getDatasetId()
            )) {

                throw new IllegalStateException(

                        "Historical dataset ownership mismatch"
                );
            }

            if (!seenComponentIds.add(
                    component.getId()
            )) {

                throw new IllegalStateException(

                        "Duplicate historical component"
                );
            }

            ComponentInput input =
                    component.toComponentInput();

            for (String feature : MetricSchema.FEATURES) {

                double value =
                        MetricSchema.getFeatureValue(
                                input.metrics(),
                                feature
                        );

                if (!Double.isFinite(value)) {

                    throw new IllegalStateException(

                            "Invalid stored metric: "
                                    + feature
                    );
                }
            }

            inputs.add(input);
        }

        return new PredictionRequest(
                List.copyOf(inputs)
        );
    }

    private void validateExecutionContext(

            AnalysisRun analysis,

            GlobalImportanceExecutionContext context

    ) {

        if (!Objects.equals(

                analysis.getDataset().getId(),

                context.datasetId()

        ) || !Objects.equals(

                analysis.getModel().getId(),

                context.modelId()

        ) || !Objects.equals(

                analysis.getDataset().getContentSha256(),

                context.datasetSha256()

        ) || !Objects.equals(

                modelIdentity(analysis),

                context.modelIdentity()

        ) || Double.compare(

                analysis.getClassificationThreshold(),

                context.classificationThreshold()

        ) != 0) {

            throw new ResourceConflictException(

                    "Historical analysis context changed"
            );
        }

        PredictionRequest currentRequest =
                buildHistoricalRequest(analysis);

        if (!currentRequest.equals(context.request())) {

            throw new ResourceConflictException(

                    "Historical analysis inputs changed"
            );
        }
    }

    private StoredGlobalImportanceResponse toResponse(

            AnalysisRun analysis,

            List<GlobalFeatureImportance> records

    ) {

        validateStoredRecords(analysis, records);

        GlobalFeatureImportance first =
                records.get(0);

        MlModel model =
                analysis.getModel();

        List<StoredGlobalFeatureImportance> items =
                records.stream()

                        .map(record ->
                                new StoredGlobalFeatureImportance(

                                        record.getId(),

                                        record.getImportanceRank(),

                                        record.getFeatureName(),

                                        record.getMeanAbsoluteShap(),

                                        record.getCreatedAt()
                                                .toInstant(
                                                        ZoneOffset.UTC
                                                )
                                )
                        )

                        .toList();

        return new StoredGlobalImportanceResponse(

                analysis.getId(),

                analysis.getDataset().getId(),

                model.getId(),

                model.getModelName(),

                model.getModelVersion(),

                model.getTrainingDataset(),

                analysis.getClassificationThreshold(),

                first.getEvaluatedComponents(),

                records.size(),

                first.getImportanceMethod(),

                first.getOutputSpace().name(),

                first.getExplainerMethod(),

                first.getExplainerVersion(),

                first.getExplanationSchemaVersion(),

                items
        );
    }

    private void validateStoredRecords(

            AnalysisRun analysis,

            List<GlobalFeatureImportance> records

    ) {

        if (records.size()
                != MetricSchema.FEATURE_COUNT) {

            throw new IllegalStateException(

                    "Stored global importance is incomplete"
            );
        }

        GlobalFeatureImportance first =
                records.get(0);

        for (GlobalFeatureImportance record : records) {

            if (!Objects.equals(

                    record.getAnalysis().getId(),

                    analysis.getId()

            ) || record.getEvaluatedComponents()

                    != analysis.getTotalComponents()

                    || !Objects.equals(

                    record.getImportanceMethod(),

                    first.getImportanceMethod()

            ) || record.getOutputSpace()

                    != first.getOutputSpace()

                    || !Objects.equals(

                    record.getExplainerMethod(),

                    first.getExplainerMethod()

            ) || !Objects.equals(

                    record.getExplainerVersion(),

                    first.getExplainerVersion()

            ) || !Objects.equals(

                    record.getExplanationSchemaVersion(),

                    first.getExplanationSchemaVersion()

            ) || record.getCreatedAt() == null) {

                throw new IllegalStateException(

                        "Inconsistent stored global importance metadata"
                );
            }
        }

        ExplanationMetadata metadata =
                new ExplanationMetadata(

                        first.getExplainerMethod(),

                        first.getExplainerVersion(),

                        first.getOutputSpace().name(),

                        first.getExplanationSchemaVersion()
                );

        List<VerifiedGlobalFeatureImportance> items =
                records.stream()

                        .map(record ->
                                new VerifiedGlobalFeatureImportance(

                                        record.getImportanceRank(),

                                        record.getFeatureName(),

                                        record.getMeanAbsoluteShap()
                                )
                        )

                        .toList();

        VerifiedGlobalImportanceResponse response =
                new VerifiedGlobalImportanceResponse(

                        analysis.getModel().getModelName(),

                        analysis.getModel().getTrainingDataset(),

                        first.getEvaluatedComponents(),

                        records.size(),

                        first.getImportanceMethod(),

                        items
                );

        try {

            GlobalImportanceValidator.validate(

                    analysis,

                    new VerifiedGlobalImportance(
                            metadata,
                            response
                    )
            );

        } catch (
                org.springframework.web.client.RestClientException
                        exception
        ) {

            throw new IllegalStateException(

                    "Stored global importance failed validation",

                    exception
            );
        }
    }
}