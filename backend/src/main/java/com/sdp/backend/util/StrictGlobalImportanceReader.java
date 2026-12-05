package com.sdp.backend.util;

import com.sdp.backend.dto.explanation.VerifiedGlobalImportanceResponse;

import org.springframework.web.client.RestClientException;

import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Set;

public final class StrictGlobalImportanceReader {

    private static final JsonMapper MAPPER =
            JsonMapper.builder()

                    .enable(
                            StreamReadFeature
                                    .STRICT_DUPLICATE_DETECTION
                    )

                    .enable(
                            DeserializationFeature
                                    .FAIL_ON_TRAILING_TOKENS
                    )

                    .enable(
                            DeserializationFeature
                                    .FAIL_ON_UNKNOWN_PROPERTIES
                    )

                    .build();

    private static final Set<String> RESPONSE_FIELDS =
            Set.of(
                    "model_name",
                    "training_dataset",
                    "total_components",
                    "number_of_features",
                    "importance_method",
                    "feature_importance"
            );

    private static final Set<String> ITEM_FIELDS =
            Set.of(
                    "rank",
                    "feature",
                    "mean_absolute_shap"
            );

    private StrictGlobalImportanceReader() {
    }

    public static VerifiedGlobalImportanceResponse read(
            String json
    ) {

        if (json == null || json.isBlank()) {

            throw new RestClientException(
                    "Empty ML global importance response"
            );
        }

        try {

            JsonNode root = MAPPER.readTree(json);

            requireFields(root, RESPONSE_FIELDS);

            requireText(root.get("model_name"));
            requireText(root.get("training_dataset"));
            requireText(root.get("importance_method"));

            requireInteger(root.get("total_components"));
            requireInteger(root.get("number_of_features"));

            JsonNode items =
                    root.get("feature_importance");

            if (!items.isArray()) {

                throw new IllegalArgumentException(
                        "feature_importance must be an array"
                );
            }

            for (JsonNode item : items) {

                requireFields(item, ITEM_FIELDS);

                requireInteger(item.get("rank"));

                requireText(item.get("feature"));

                JsonNode importance =
                        item.get("mean_absolute_shap");

                if (!importance.isNumber()) {

                    throw new IllegalArgumentException(
                            "SHAP importance must be numeric"
                    );
                }
            }

            return MAPPER.treeToValue(
                    root,
                    VerifiedGlobalImportanceResponse.class
            );

        } catch (RuntimeException exception) {

            throw new RestClientException(
                    "Invalid global importance JSON response",
                    exception
            );
        }
    }

    private static void requireFields(
            JsonNode node,
            Set<String> expected
    ) {

        if (node == null
                || !node.isObject()
                || node.size() != expected.size()) {

            throw new IllegalArgumentException(
                    "Unexpected JSON object fields"
            );
        }

        for (String field : expected) {

            if (!node.hasNonNull(field)) {

                throw new IllegalArgumentException(
                        "Missing JSON field: " + field
                );
            }
        }
    }

    private static void requireText(JsonNode node) {

        if (node == null || !node.isString()) {

            throw new IllegalArgumentException(
                    "Expected JSON string"
            );
        }
    }

    private static void requireInteger(JsonNode node) {

        if (node == null
                || !node.isIntegralNumber()
                || !node.canConvertToInt()) {

            throw new IllegalArgumentException(
                    "Expected JSON integer"
            );
        }
    }
}