package com.sdp.backend.util;

import com.sdp.backend.dto.explanation
        .VerifiedGlobalImportanceResponse;

import org.junit.jupiter.api.Test;

import org.springframework.web.client.RestClientException;

import static org.junit.jupiter.api.Assertions.*;

class StrictGlobalImportanceReaderTest {

    private String validJson() {

        return """
                {
                    "model_name": "Random Forest",
                    "training_dataset": "ant-1.7",
                    "total_components": 745,
                    "number_of_features": 20,
                    "importance_method": "Mean Absolute SHAP",
                    "feature_importance": [
                        {
                            "rank": 1,
                            "feature": "loc",
                            "mean_absolute_shap": 0.05
                        }
                    ]
                }
                """;
    }

    private void assertRejected(String json) {

        assertThrows(
                RestClientException.class,
                () -> StrictGlobalImportanceReader.read(json)
        );
    }

    @Test
    void shouldDeserializeValidJson() {

        VerifiedGlobalImportanceResponse response =
                StrictGlobalImportanceReader.read(
                        validJson()
                );

        assertNotNull(response);

        assertEquals(
                "Random Forest",
                response.model_name()
        );

        assertEquals(
                745,
                response.total_components()
        );

        assertEquals(
                20,
                response.number_of_features()
        );

        assertEquals(
                "loc",
                response.feature_importance()
                        .get(0)
                        .feature()
        );

        assertEquals(
                0.05,
                response.feature_importance()
                        .get(0)
                        .mean_absolute_shap(),
                1e-12
        );
    }

    @Test
    void shouldRejectNullResponse() {

        assertRejected(null);
    }

    @Test
    void shouldRejectBlankResponse() {

        assertRejected(" ");
    }

    @Test
    void shouldRejectMalformedJson() {

        assertRejected("{invalid-json");
    }

    @Test
    void shouldRejectMissingField() {

        assertRejected(
                validJson().replace(
                        "\"total_components\": 745,",
                        ""
                )
        );
    }

    @Test
    void shouldRejectUnknownRootField() {

        assertRejected(
                validJson().replace(
                        "\"total_components\": 745,",
                        """
                        "total_components": 745,
                        "unexpected": true,
                        """
                )
        );
    }

    @Test
    void shouldRejectUnknownItemField() {

        assertRejected(
                validJson().replace(
                        "\"rank\": 1,",
                        """
                        "rank": 1,
                        "unexpected": true,
                        """
                )
        );
    }

    @Test
    void shouldRejectDuplicateJsonKey() {

        assertRejected(
                validJson().replace(
                        "\"rank\": 1,",
                        """
                        "rank": 1,
                        "rank": 2,
                        """
                )
        );
    }

    @Test
    void shouldRejectStringRank() {

        assertRejected(
                validJson().replace(
                        "\"rank\": 1",
                        "\"rank\": \"1\""
                )
        );
    }

    @Test
    void shouldRejectFractionalRank() {

        assertRejected(
                validJson().replace(
                        "\"rank\": 1",
                        "\"rank\": 1.5"
                )
        );
    }

    @Test
    void shouldRejectStringImportance() {

        assertRejected(
                validJson().replace(
                        "\"mean_absolute_shap\": 0.05",
                        "\"mean_absolute_shap\": \"0.05\""
                )
        );
    }

    @Test
    void shouldRejectNullImportance() {

        assertRejected(
                validJson().replace(
                        "\"mean_absolute_shap\": 0.05",
                        "\"mean_absolute_shap\": null"
                )
        );
    }

    @Test
    void shouldRejectNumericFeatureName() {

        assertRejected(
                validJson().replace(
                        "\"feature\": \"loc\"",
                        "\"feature\": 123"
                )
        );
    }

    @Test
    void shouldRejectTrailingJson() {

        assertRejected(validJson() + "{}");
    }

    @Test
    void shouldRejectNonArrayImportance() {

        assertRejected("""
                {
                    "model_name": "Random Forest",
                    "training_dataset": "ant-1.7",
                    "total_components": 745,
                    "number_of_features": 20,
                    "importance_method": "Mean Absolute SHAP",
                    "feature_importance": {}
                }
                """);
    }
}