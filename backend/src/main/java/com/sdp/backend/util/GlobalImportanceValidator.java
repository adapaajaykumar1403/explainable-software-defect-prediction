package com.sdp.backend.util;

import com.sdp.backend.dto.explanation.ExplanationMetadata;
import com.sdp.backend.dto.explanation.VerifiedGlobalImportance;
import com.sdp.backend.dto.explanation.VerifiedGlobalImportanceResponse;
import com.sdp.backend.dto.explanation.VerifiedGlobalFeatureImportance;

import com.sdp.backend.entity.AnalysisRun;
import com.sdp.backend.entity.AnalysisStatus;
import com.sdp.backend.entity.MlAlgorithm;

import org.springframework.web.client.RestClientException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class GlobalImportanceValidator {

    public static final String IMPORTANCE_METHOD =
            "Mean Absolute SHAP";

    private GlobalImportanceValidator() {
    }

    public static void validate(
            AnalysisRun analysis,
            VerifiedGlobalImportance verified
    ) {

        if (analysis == null) {

            reject("Missing analysis");
        }

        if (analysis.getStatus()
                != AnalysisStatus.COMPLETED) {

            reject("Analysis is not completed");
        }

        if (verified == null
                || verified.metadata() == null
                || verified.response() == null) {

            reject("Missing global importance response");
        }

        ExplanationMetadata metadata =
                verified.metadata();

        VerifiedGlobalImportanceResponse response =
                verified.response();

        validateMetadata(metadata);

        // Validate historical model contract.

        if (analysis.getModel().getAlgorithm()
                != MlAlgorithm.RANDOM_FOREST) {

            reject("Unsupported model explanation contract");
        }

        if (!MetricSchema.VERSION.equals(
                analysis.getModel().getMetricSchemaVersion()
        )) {

            reject("Unsupported metric schema");
        }

        if (analysis.getModel().getNumberOfFeatures()
                != MetricSchema.FEATURE_COUNT) {

            reject("Historical model feature count mismatch");
        }

        if (!Objects.equals(
                analysis.getModel().getModelName(),
                response.model_name()
        )) {

            reject("Model name mismatch");
        }

        if (!Objects.equals(
                analysis.getModel().getTrainingDataset(),
                response.training_dataset()
        )) {

            reject("Model training dataset mismatch");
        }

        // Validate complete analysis coverage.

        if (analysis.getTotalComponents() <= 0) {

            reject("Analysis contains no components");
        }

        if (!Objects.equals(
                analysis.getTotalComponents(),
                response.total_components()
        )) {

            reject("Evaluated component count mismatch");
        }

        if (!Objects.equals(
                MetricSchema.FEATURE_COUNT,
                response.number_of_features()
        )) {

            reject("Incorrect number of features");
        }

        if (!IMPORTANCE_METHOD.equals(
                response.importance_method()
        )) {

            reject("Unsupported importance method");
        }

        validateFeatureImportance(
                response.feature_importance()
        );

        if (!MetricSchema.VERSION.equals(
                analysis.getDataset().getMetricSchemaVersion()
        )) {

            reject("Unsupported dataset metric schema");
        }
    }

    public static void validateMetadata(
            ExplanationMetadata metadata
    ) {

        if (metadata == null) {

            reject("Missing explanation metadata");
        }

        if (!"TreeExplainer".equals(
                metadata.explainerMethod()
        )) {

            reject("Unsupported explainer method");
        }

        if (!"PROBABILITY".equals(
                metadata.outputSpace()
        )) {

            reject("Unsupported explanation output space");
        }

        if (!"shap-probability-v1".equals(
                metadata.explanationSchemaVersion()
        )) {

            reject("Unsupported explanation schema version");
        }

        String version =
                metadata.explainerVersion();

        if (version == null
                || version.isBlank()
                || version.length() > 100) {

            reject("Invalid explainer version");
        }
    }

    public static void validateFeatureImportance(
            List<VerifiedGlobalFeatureImportance> items
    ) {

        if (items == null
                || items.size()
                != MetricSchema.FEATURE_COUNT) {

            reject("Exactly 20 importance records are required");
        }

        Set<String> seenFeatures =
                new HashSet<>();

        double previousImportance =
                Double.POSITIVE_INFINITY;

        for (int i = 0; i < items.size(); i++) {

            VerifiedGlobalFeatureImportance item =
                    items.get(i);

            if (item == null) {

                reject("Missing feature importance record");
            }

            String feature =
                    item.feature();

            Integer rank =
                    item.rank();

            Double importance =
                    item.mean_absolute_shap();

            // Validate feature identity.

            if (!MetricSchema.isSupportedFeature(feature)) {

                reject("Unsupported feature: " + feature);
            }

            if (!seenFeatures.add(feature)) {

                reject("Duplicate feature: " + feature);
            }

            // Validate rank.

            if (rank == null || rank != i + 1) {

                reject(
                        "Invalid importance rank for: "
                                + feature
                );
            }

            // Validate numerical value.

            if (importance == null
                    || !Double.isFinite(importance)
                    || importance < 0.0) {

                reject(
                        "Invalid mean absolute SHAP for: "
                                + feature
                );
            }

            // Validate descending ranking.

            if (importance > previousImportance) {

                reject(
                        "Feature importance is not "
                                + "in descending order"
                );
            }

            previousImportance = importance;
        }

        if (!seenFeatures.equals(
                new HashSet<>(MetricSchema.FEATURES)
        )) {

            reject("Incomplete software metric coverage");
        }
    }

    private static void reject(String message) {

        throw new RestClientException(
                "Invalid ML global importance: " + message
        );
    }
}