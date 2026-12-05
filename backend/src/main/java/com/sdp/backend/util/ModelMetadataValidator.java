
package com.sdp.backend.util;

import com.sdp.backend.dto.model.DeployedModelInfo;
import com.sdp.backend.entity.MlAlgorithm;

import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

public final class ModelMetadataValidator {

    private static final List<String> EXPECTED_FEATURES =
            List.of(
                    "wmc", "dit", "noc", "cbo", "rfc",
                    "lcom", "ca", "ce", "npm", "lcom3",
                    "loc", "dam", "moa", "mfa", "cam",
                    "ic", "cbm", "amc", "max_cc", "avg_cc"
            );

    private ModelMetadataValidator() {
    }

    public static void validate(DeployedModelInfo info) {

        if (info == null) {
            reject("Model information is missing");
        }

        validateText(info.model_key(), 80, "model_key");

        validateText(info.model_name(), 150, "model_name");

        validateText(info.model_version(), 50, "model_version");

        validateText(
                info.training_dataset(),
                500,
                "training_dataset"
        );

        validateText(
                info.artifact_reference(),
                500,
                "artifact_reference"
        );

        if (!info.model_key().matches("[a-z0-9_]+")) {
            reject("Invalid model key");
        }

        if (!"promise-20-v1".equals(
                info.metric_schema_version()
        )) {
            reject("Unsupported metric schema");
        }

        if (info.number_of_features() == null
                || info.number_of_features() != 20) {

            reject("Invalid feature count");
        }

        if (!EXPECTED_FEATURES.equals(info.features())) {

            reject("Model feature order mismatch");
        }

        Double threshold =
                info.classification_threshold();

        if (threshold == null
                || !Double.isFinite(threshold)
                || threshold < 0
                || threshold > 1) {

            reject("Invalid classification threshold");
        }

        if (!Map.of(
                "0", "Non-defective",
                "1", "Defective"
        ).equals(info.class_labels())) {

            reject("Invalid class label mapping");
        }

        validateHash(
                info.artifact_sha256(),
                "artifact_sha256"
        );

        validateHash(
                info.config_sha256(),
                "config_sha256"
        );

        MlAlgorithm algorithm;

        try {

            algorithm =
                    MlAlgorithm.valueOf(info.algorithm());

        } catch (IllegalArgumentException
                 | NullPointerException exception) {

            throw new RestClientException(
                    "Unsupported ML algorithm",
                    exception
            );
        }

        String expectedKey = switch (algorithm) {

            case RANDOM_FOREST -> "random_forest";

            case DECISION_TREE -> "decision_tree";

            case XGBOOST -> "xgboost";

            case LOGISTIC_REGRESSION ->
                    "logistic_regression";
        };

        if (!expectedKey.equals(info.model_key())) {

            reject("Model key and algorithm mismatch");
        }
    }

    private static void validateText(
            String value,
            int maximumLength,
            String field
    ) {

        if (value == null
                || value.isBlank()
                || value.length() > maximumLength) {

            reject("Invalid field: " + field);
        }
    }

    private static void validateHash(
            String value,
            String field
    ) {

        if (value == null
                || !value.matches("[0-9a-f]{64}")) {

            reject("Invalid SHA-256 field: " + field);
        }
    }

    private static void reject(String message) {

        throw new RestClientException(message);
    }
}
