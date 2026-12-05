
package com.sdp.backend.service;

import com.sdp.backend.dto.analysis.ModelIdentity;

import com.sdp.backend.dto.explanation.*;

import com.sdp.backend.dto.ml.ExplanationRequest;
import com.sdp.backend.dto.ml.SoftwareMetrics;

import com.sdp.backend.entity.*;

import com.sdp.backend.exception.ResourceConflictException;
import com.sdp.backend.exception.ResourceNotFoundException;

import com.sdp.backend.repository.*;

import com.sdp.backend.util.MetricSchema;
import com.sdp.backend.util.ShapExplanationValidator;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ExplanationTransactionService {

    private final AnalysisRunRepository
            analysisRepository;

    private final PredictionResultRepository
            predictionRepository;

    private final ComponentExplanationRepository
            explanationRepository;

    private final ShapFeatureContributionRepository
            contributionRepository;

    public ExplanationTransactionService(
            AnalysisRunRepository analysisRepository,

            PredictionResultRepository predictionRepository,

            ComponentExplanationRepository explanationRepository,

            ShapFeatureContributionRepository contributionRepository
    ) {

        this.analysisRepository = analysisRepository;

        this.predictionRepository = predictionRepository;

        this.explanationRepository = explanationRepository;

        this.contributionRepository = contributionRepository;
    }

    @Transactional(readOnly = true)
    public ExplanationExecutionContext prepareExplanation(
            Long analysisId,
            Long predictionId
    ) {

        PredictionResult prediction =
                findCompletedPrediction(
                        analysisId,
                        predictionId
                );

        Optional<ComponentExplanation> existing =
                explanationRepository
                        .findByPrediction_Id(predictionId);

        if (existing.isPresent()) {

            return new ExplanationExecutionContext(

                    analysisId,

                    predictionId,

                    null,

                    null,

                    toResponse(existing.get())
            );
        }

        MlModel model =
                prediction.getAnalysis().getModel();

        ModelIdentity identity =
                new ModelIdentity(

                        model.getModelKey(),

                        model.getModelVersion(),

                        model.getArtifactSha256(),

                        model.getConfigSha256()
                );

        ExplanationRequest request =
                new ExplanationRequest(

                        prediction.getComponent()
                                .toComponentInput()
                );

        return new ExplanationExecutionContext(

                analysisId,

                predictionId,

                identity,

                request,

                null
        );
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExplanationGenerationResponse saveOrReuseExplanation(
            Long analysisId,
            Long predictionId,
            VerifiedExplanation explanation
    ) {

        PredictionResult prediction =
                predictionRepository
                        .findByIdForUpdate(predictionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Prediction not found: "
                                                + predictionId
                                )
                        );

        validatePredictionOwnership(
                prediction,
                analysisId
        );

        // Another request may have cached the explanation
        // while our FastAPI computation was in progress.

        Optional<ComponentExplanation> existing =
                explanationRepository
                        .findByPrediction_Id(predictionId);

        if (existing.isPresent()) {

            return new ExplanationGenerationResponse(

                    false,

                    "Existing cached explanation returned",

                    toResponse(existing.get())
            );
        }

        // Independently validate the complete ML response.

        ShapExplanationValidator.validate(
                prediction,
                explanation
        );

        ExplanationMetadata metadata =
                explanation.metadata();

        VerifiedExplanationResponse response =
                explanation.response();

        ComponentExplanation entity =
                new ComponentExplanation(

                        prediction,

                        response.base_value(),

                        response.reconstructed_probability(),

                        ExplanationOutputSpace.valueOf(
                                metadata.outputSpace()
                        ),

                        metadata.explainerMethod(),

                        metadata.explainerVersion(),

                        metadata.explanationSchemaVersion(),

                        MetricSchema.FEATURE_COUNT
                );

        ComponentExplanation saved =
                explanationRepository.saveAndFlush(entity);

        List<ShapFeatureContribution> contributions =
                new ArrayList<>(
                        MetricSchema.FEATURE_COUNT
                );

        for (VerifiedFeatureContribution contribution
                : response.feature_contributions()) {

            contributions.add(

                    new ShapFeatureContribution(

                            saved,

                            contribution.feature(),

                            contribution.shap_value()
                    )
            );
        }

        contributionRepository.saveAll(contributions);

        contributionRepository.flush();

        return new ExplanationGenerationResponse(

                true,

                "SHAP explanation generated and stored",

                toResponse(saved)
        );
    }

    @Transactional(readOnly = true)
    public StoredExplanationResponse getCachedExplanation(
            Long analysisId,
            Long predictionId
    ) {

        findCompletedPrediction(
                analysisId,
                predictionId
        );

        ComponentExplanation explanation =
                explanationRepository
                        .findByPrediction_Id(predictionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Cached explanation not found "
                                                + "for prediction: "
                                                + predictionId
                                )
                        );

        return toResponse(explanation);
    }

    @Transactional(readOnly = true)
    public List<StoredExplanationResponse> getAnalysisExplanations(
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

        if (analysis.getStatus()
                != AnalysisStatus.COMPLETED) {

            throw new ResourceConflictException(
                    "Explanations require a completed analysis"
            );
        }

        return explanationRepository

                .findByPrediction_Analysis_IdOrderByCreatedAtDescIdDesc(
                        analysisId
                )

                .stream()

                .map(this::toResponse)

                .toList();
    }

    private PredictionResult findCompletedPrediction(
            Long analysisId,
            Long predictionId
    ) {

        PredictionResult prediction =
                predictionRepository
                        .findById(predictionId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Prediction not found: "
                                                + predictionId
                                )
                        );

        validatePredictionOwnership(
                prediction,
                analysisId
        );

        return prediction;
    }


    private void validatePredictionOwnership(
            PredictionResult prediction,
            Long analysisId
    ) {

        if (!Objects.equals(

                prediction.getAnalysis().getId(),

                analysisId
        )) {

            throw new ResourceNotFoundException(
                    "Prediction does not belong "
                            + "to the requested analysis"
            );
        }

        if (prediction.getAnalysis().getStatus()
                != AnalysisStatus.COMPLETED) {

            throw new ResourceConflictException(
                    "Explanations require a completed analysis"
            );
        }
    }

    private StoredExplanationResponse toResponse(
            ComponentExplanation explanation
    ) {

        PredictionResult prediction =
                explanation.getPrediction();

        AnalysisRun analysis =
                prediction.getAnalysis();

        DatasetComponent component =
                prediction.getComponent();

        MlModel model =
                analysis.getModel();

        SoftwareMetrics metrics =
                component.getMetrics()
                        .toSoftwareMetrics();

        List<ShapFeatureContribution> storedContributions =
                contributionRepository
                        .findContributionsByAbsoluteImportance(
                                explanation.getId()
                        );

        if (storedContributions.size()
                != explanation.getNumberOfFeatures()) {

            throw new IllegalStateException(
                    "Stored SHAP explanation is incomplete"
            );
        }

        List<StoredShapContributionResponse> contributions =
                storedContributions.stream()

                        .map(contribution ->
                                new StoredShapContributionResponse(

                                        contribution.getFeatureName(),

                                        MetricSchema.getFeatureValue(
                                                metrics,
                                                contribution.getFeatureName()
                                        ),

                                        contribution.getShapValue(),

                                        contribution.getAbsoluteShap(),

                                        contribution.getImpact()
                                )
                        )

                        .toList();

        return new StoredExplanationResponse(

                explanation.getId(),

                analysis.getId(),

                prediction.getId(),

                component.getId(),

                component.getComponentName(),

                model.getModelName(),

                model.getModelVersion(),

                analysis.getClassificationThreshold(),

                prediction.getDefectProbability(),

                prediction.getPredictedDefect(),

                prediction.getPredictionLabel(),

                component.getActualDefectLabel(),

                explanation.getBaseValue(),

                explanation.getReconstructedValue(),

                explanation.getOutputSpace().name(),

                explanation.isExplanationValid(),

                explanation.getExplainerMethod(),

                explanation.getExplainerVersion(),

                explanation.getExplanationSchemaVersion(),

                explanation.getNumberOfFeatures(),

                explanation.getCreatedAt()
                        .toInstant(ZoneOffset.UTC),

                contributions
        );
    }
}