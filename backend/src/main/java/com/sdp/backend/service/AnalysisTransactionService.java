
package com.sdp.backend.service;

import com.sdp.backend.dto.analysis.*;

import com.sdp.backend.dto.ml.PredictionRequest;

import com.sdp.backend.entity.*;
import com.sdp.backend.exception.*;
import com.sdp.backend.repository.*;

import com.sdp.backend.util.AnalysisResultValidator;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalysisTransactionService {

    private final DatasetRepository datasetRepository;

    private final MlModelRepository modelRepository;

    private final DatasetComponentRepository
            componentRepository;

    private final AnalysisRunRepository
            analysisRepository;

    private final PredictionResultRepository
            predictionRepository;

    private final DatasetPersistenceService
            datasetService;

    public AnalysisTransactionService(
            DatasetRepository datasetRepository,
            MlModelRepository modelRepository,
            DatasetComponentRepository componentRepository,
            AnalysisRunRepository analysisRepository,
            PredictionResultRepository predictionRepository,
            DatasetPersistenceService datasetService
    ) {

        this.datasetRepository = datasetRepository;

        this.modelRepository = modelRepository;

        this.componentRepository = componentRepository;

        this.analysisRepository = analysisRepository;

        this.predictionRepository = predictionRepository;

        this.datasetService = datasetService;
    }

    @Transactional
    public AnalysisExecutionContext startAnalysis(
            Long datasetId,
            Long modelId
    ) {

        Dataset dataset = datasetRepository
                .findById(datasetId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Dataset not found: " + datasetId
                        )
                );

        MlModel model = modelRepository
                .findById(modelId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Model not found: " + modelId
                        )
                );

        if (!model.isActive()) {

            throw new ResourceConflictException(
                    "Selected model is inactive"
            );
        }

        if (!model.getMetricSchemaVersion().equals(
                dataset.getMetricSchemaVersion()
        )) {

            throw new ResourceConflictException(
                    "Dataset and model metric schemas "
                            + "are incompatible"
            );
        }

        if (model.getNumberOfFeatures() != 20) {

            throw new ResourceConflictException(
                    "Model feature count is incompatible"
            );
        }

        PredictionRequest request =
                datasetService.buildPredictionRequest(
                        datasetId
                );

        AnalysisRun analysis =
                new AnalysisRun(dataset, model);

        AnalysisRun saved =
                analysisRepository.saveAndFlush(analysis);

        ModelIdentity identity = new ModelIdentity(

                model.getModelKey(),

                model.getModelVersion(),

                model.getArtifactSha256(),

                model.getConfigSha256()
        );

        return new AnalysisExecutionContext(

                saved.getId(),

                identity,

                request
        );
    }


    @Transactional
    public AnalysisResponse completeAnalysis(
            Long analysisId,
            VerifiedPrioritizationResponse response,
            long executionTimeMs
    ) {

        AnalysisRun analysis = analysisRepository
                .findByIdForUpdate(analysisId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Analysis not found: " + analysisId
                        )
                );

        if (analysis.getStatus() != AnalysisStatus.RUNNING) {

            throw new ResourceConflictException(
                    "Analysis is no longer running"
            );
        }

        if (predictionRepository.countByAnalysis_Id(
                analysisId
        ) != 0) {

            throw new IllegalStateException(
                    "Running analysis already contains predictions"
            );
        }

        Long datasetId =
                analysis.getDataset().getId();

        List<DatasetComponent> components =
                componentRepository
                        .findByDataset_IdOrderByComponentOrderAsc(
                                datasetId
                        );

        AnalysisResultValidator.validate(
                analysis,
                components,
                response
        );

        Map<String, DatasetComponent> componentMap =
                new HashMap<>();

        for (DatasetComponent component : components) {

            componentMap.put(
                    component.getComponentName(),
                    component
            );
        }

        List<PredictionResult> predictions =
                new ArrayList<>(components.size());

        for (VerifiedPrioritizationResult result
                : response.rankings()) {

            DatasetComponent component =
                    componentMap.get(result.component());

            PredictionResult prediction =
                    new PredictionResult(

                            analysis,

                            component,

                            result.defect_probability(),

                            result.predicted_defect(),

                            result.risk_rank()
                    );

            predictions.add(prediction);
        }

        predictionRepository.saveAll(predictions);

        predictionRepository.flush();

        analysis.markCompleted(

                response.predicted_defective(),

                response.predicted_non_defective(),

                executionTimeMs
        );

        analysisRepository.saveAndFlush(analysis);

        return toAnalysisResponse(analysis);
    }

    @Transactional
    public void failAnalysis(
            Long analysisId,
            String reason,
            long executionTimeMs
    ) {

        AnalysisRun analysis = analysisRepository
                .findByIdForUpdate(analysisId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Analysis not found: " + analysisId
                        )
                );

        if (analysis.getStatus() != AnalysisStatus.RUNNING) {

            return;
        }

        analysis.markFailed(
                reason,
                executionTimeMs
        );

        analysisRepository.saveAndFlush(analysis);
    }

    @Transactional(readOnly = true)
    public AnalysisResponse getAnalysis(Long analysisId) {

        return toAnalysisResponse(
                findAnalysis(analysisId)
        );
    }


    @Transactional(readOnly = true)
    public List<AnalysisResponse> getDatasetAnalyses(
            Long datasetId
    ) {

        if (!datasetRepository.existsById(datasetId)) {

            throw new ResourceNotFoundException(
                    "Dataset not found: " + datasetId
            );
        }

        return analysisRepository
                .findByDataset_IdOrderByStartedAtDescIdDesc(
                        datasetId
                )
                .stream()
                .map(this::toAnalysisResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<StoredPredictionResponse> getPredictions(
            Long analysisId
    ) {

        requireCompletedAnalysis(analysisId);

        return predictionRepository
                .findByAnalysis_IdOrderByComponent_ComponentOrderAsc(
                        analysisId
                )
                .stream()
                .map(this::toPredictionResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<StoredPredictionResponse> getRankings(
            Long analysisId
    ) {

        requireCompletedAnalysis(analysisId);

        return predictionRepository
                .findByAnalysis_IdOrderByRiskRankAsc(
                        analysisId
                )
                .stream()
                .map(this::toPredictionResponse)
                .toList();
    }

    private AnalysisRun findAnalysis(Long analysisId) {

        return analysisRepository
                .findById(analysisId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Analysis not found: " + analysisId
                        )
                );
    }


    private void requireCompletedAnalysis(
            Long analysisId
    ) {

        AnalysisRun analysis =
                findAnalysis(analysisId);

        if (analysis.getStatus()
                != AnalysisStatus.COMPLETED) {

            throw new ResourceConflictException(
                    "Predictions are only available "
                            + "for completed analyses"
            );
        }
    }


    private AnalysisResponse toAnalysisResponse(
            AnalysisRun analysis
    ) {

        return new AnalysisResponse(

                analysis.getId(),

                analysis.getDataset().getId(),

                analysis.getDataset().getDatasetName(),

                analysis.getModel().getId(),

                analysis.getModel().getModelName(),

                analysis.getModel().getModelVersion(),

                analysis.getClassificationThreshold(),

                analysis.getStatus().name(),

                analysis.getTotalComponents(),

                analysis.getPredictedDefective(),

                analysis.getPredictedNonDefective(),

                toInstant(analysis.getStartedAt()),

                toInstant(analysis.getCompletedAt()),

                analysis.getExecutionTimeMs(),

                analysis.getFailureReason()
        );
    }


    private StoredPredictionResponse toPredictionResponse(
            PredictionResult prediction
    ) {

        DatasetComponent component =
                prediction.getComponent();

        return new StoredPredictionResponse(

                prediction.getId(),

                prediction.getAnalysis().getId(),

                component.getId(),

                component.getComponentName(),

                component.getComponentOrder(),

                prediction.getDefectProbability(),

                prediction.getPredictedDefect(),

                prediction.getPredictionLabel(),

                prediction.getRiskRank(),

                component.getActualDefectLabel()
        );
    }


    private Instant toInstant(LocalDateTime value) {

        return value == null
                ? null
                : value.toInstant(ZoneOffset.UTC);
    }
}