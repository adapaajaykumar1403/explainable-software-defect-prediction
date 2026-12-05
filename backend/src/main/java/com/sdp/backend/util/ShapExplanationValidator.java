
package com.sdp.backend.util;

import com.sdp.backend.dto.explanation.*;

import com.sdp.backend.dto.ml.SoftwareMetrics;

import com.sdp.backend.entity.MlAlgorithm;
import com.sdp.backend.entity.PredictionResult;

import org.springframework.web.client.RestClientException;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public final class ShapExplanationValidator {

    public static final double TOLERANCE = 1e-8;

    private ShapExplanationValidator() {
    }

    public static void validate(
            PredictionResult prediction,
            VerifiedExplanation explanation
    ) {

        if (explanation == null
                || explanation.metadata() == null
                || explanation.response() == null) {

            reject("Missing explanation response");
        }

        ExplanationMetadata metadata =
                explanation.metadata();

        VerifiedExplanationResponse response =
                explanation.response();

        validateMetadata(metadata);

        if (prediction.getAnalysis()
                .getModel()
                .getAlgorithm()
                != MlAlgorithm.RANDOM_FOREST) {

            reject("Unsupported model explanation contract");
        }

        if (!MetricSchema.VERSION.equals(
                prediction.getAnalysis()
                        .getModel()
                        .getMetricSchemaVersion()
        )) {

            reject("Unsupported metric schema");
        }

        if (!Objects.equals(
                prediction.getComponent()
                        .getComponentName(),

                response.component()
        )) {

            reject("Component identity mismatch");
        }

        if (!Objects.equals(
                prediction.getAnalysis()
                        .getModel()
                        .getModelName(),

                response.model_name()
        )) {

            reject("Model name mismatch");
        }

        validateProbability(
                response.defect_probability(),
                "defect_probability"
        );

        requireClose(

                prediction.getDefectProbability(),

                response.defect_probability(),

                "Stored prediction score mismatch"
        );

        Double threshold =
                response.classification_threshold();

        validateProbability(
                threshold,
                "classification_threshold"
        );

        if (Double.compare(

                prediction.getAnalysis()
                        .getClassificationThreshold(),

                threshold

        ) != 0) {

            reject("Classification threshold mismatch");
        }

        if (!Objects.equals(
                prediction.getPredictedDefect(),
                response.predicted_defect()
        )) {

            reject("Predicted class mismatch");
        }

        int expectedClass =
                response.defect_probability()
                        >= threshold ? 1 : 0;

        if (response.predicted_defect()
                != expectedClass) {

            reject("Prediction and threshold disagree");
        }

        if (!prediction.getPredictionLabel().equals(
                response.prediction_label()
        )) {

            reject("Prediction label mismatch");
        }

        if (!Boolean.TRUE.equals(
                response.explanation_valid()
        )) {

            reject("ML service reported invalid explanation");
        }

        validateProbability(
                response.base_value(),
                "base_value"
        );

        validateFinite(
                response.reconstructed_probability(),
                "reconstructed_probability"
        );

        if (response.feature_contributions() == null
                || response.feature_contributions().size()
                != MetricSchema.FEATURE_COUNT) {

            reject("Incorrect number of SHAP contributions");
        }

        SoftwareMetrics storedMetrics =
                prediction.getComponent()
                        .getMetrics()
                        .toSoftwareMetrics();

        Set<String> seenFeatures = new HashSet<>();

        double sum = 0.0;

        for (VerifiedFeatureContribution contribution
                : response.feature_contributions()) {

            if (contribution == null) {

                reject("Missing SHAP contribution");
            }

            String feature = contribution.feature();

            if (!MetricSchema.isSupportedFeature(feature)) {

                reject("Unsupported feature: " + feature);
            }

            if (!seenFeatures.add(feature)) {

                reject("Duplicate feature: " + feature);
            }

            validateFinite(
                    contribution.feature_value(),
                    "feature_value"
            );

            double storedFeatureValue =
                    MetricSchema.getFeatureValue(
                            storedMetrics,
                            feature
                    );

            if (Double.compare(
                    storedFeatureValue,
                    contribution.feature_value()
            ) != 0) {

                reject("Stored feature value mismatch: "
                        + feature);
            }

            validateFinite(
                    contribution.shap_value(),
                    "shap_value"
            );

            validateFinite(
                    contribution.absolute_shap(),
                    "absolute_shap"
            );

            if (contribution.absolute_shap() < 0) {

                reject("Negative absolute SHAP value");
            }

            requireClose(

                    Math.abs(contribution.shap_value()),

                    contribution.absolute_shap(),

                    "Absolute SHAP mismatch: " + feature
            );

            sum += contribution.shap_value();

            if (!Double.isFinite(sum)) {

                reject("Non-finite SHAP sum");
            }
        }

        if (seenFeatures.size()
                != MetricSchema.FEATURE_COUNT) {

            reject("Incomplete SHAP feature coverage");
        }

        double reconstructed =
                response.base_value() + sum;

        validateFinite(
                reconstructed,
                "independent reconstruction"
        );

        requireClose(

                reconstructed,

                response.reconstructed_probability(),

                "Reported SHAP reconstruction mismatch"
        );

        requireClose(

                reconstructed,

                response.defect_probability(),

                "SHAP additivity validation failed"
        );

        requireClose(

                reconstructed,

                prediction.getDefectProbability(),

                "SHAP does not reconstruct stored prediction"
        );
    }

    private static void validateMetadata(
            ExplanationMetadata metadata
    ) {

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

    private static void validateProbability(
            Double value,
            String field
    ) {

        validateFinite(value, field);

        if (value < 0 || value > 1) {

            reject("Invalid probability: " + field);
        }
    }

    private static void validateFinite(
            Double value,
            String field
    ) {

        if (value == null
                || !Double.isFinite(value)) {

            reject("Invalid numerical value: " + field);
        }
    }

    private static void requireClose(
            double expected,
            double actual,
            String message
    ) {

        if (!Double.isFinite(expected)
                || !Double.isFinite(actual)
                || Math.abs(expected - actual)
                > TOLERANCE) {

            reject(message);
        }
    }

    private static void reject(String message) {

        throw new RestClientException(
                "Invalid ML explanation: " + message
        );
    }
}
