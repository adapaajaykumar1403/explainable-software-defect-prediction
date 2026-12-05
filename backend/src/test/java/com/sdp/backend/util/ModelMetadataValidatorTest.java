
package com.sdp.backend.util;

import com.sdp.backend.dto.model.DeployedModelInfo;

import com.sdp.backend.integration.ModelAnalysisTestFixtures;

import org.junit.jupiter.api.Test;

import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelMetadataValidatorTest {

    @Test
    void shouldAcceptValidMetadata() {

        assertDoesNotThrow(
                () -> ModelMetadataValidator.validate(
                        ModelAnalysisTestFixtures.validModel()
                )
        );
    }

    @Test
    void shouldRejectMissingMetadata() {

        assertThrows(
                RestClientException.class,
                () -> ModelMetadataValidator.validate(null)
        );
    }

    @Test
    void shouldRejectInvalidArtifactHash() {

        DeployedModelInfo model =
                ModelAnalysisTestFixtures.model(
                        "test-1.0.0",
                        "invalid-hash",
                        "b".repeat(64),
                        0.40
                );

        assertThrows(
                RestClientException.class,
                () -> ModelMetadataValidator.validate(model)
        );
    }

    @Test
    void shouldRejectInvalidConfigHash() {

        DeployedModelInfo model =
                ModelAnalysisTestFixtures.model(
                        "test-1.0.0",
                        "a".repeat(64),
                        "invalid-config",
                        0.40
                );

        assertThrows(
                RestClientException.class,
                () -> ModelMetadataValidator.validate(model)
        );
    }

    @Test
    void shouldRejectMissingThreshold() {

        DeployedModelInfo model =
                ModelAnalysisTestFixtures.model(
                        "test-1.0.0",
                        "a".repeat(64),
                        "b".repeat(64),
                        null
                );

        assertThrows(
                RestClientException.class,
                () -> ModelMetadataValidator.validate(model)
        );
    }

    @Test
    void shouldRejectOutOfRangeThreshold() {

        DeployedModelInfo model =
                ModelAnalysisTestFixtures.model(
                        "test-1.0.0",
                        "a".repeat(64),
                        "b".repeat(64),
                        1.50
                );

        assertThrows(
                RestClientException.class,
                () -> ModelMetadataValidator.validate(model)
        );
    }

    @Test
    void shouldRejectNonFiniteThreshold() {

        DeployedModelInfo model =
                ModelAnalysisTestFixtures.model(
                        "test-1.0.0",
                        "a".repeat(64),
                        "b".repeat(64),
                        Double.NaN
                );

        assertThrows(
                RestClientException.class,
                () -> ModelMetadataValidator.validate(model)
        );
    }

    @Test
    void shouldRejectIncorrectFeatureOrder() {

        DeployedModelInfo valid =
                ModelAnalysisTestFixtures.validModel();

        List<String> reordered =
                new ArrayList<>(valid.features());

        Collections.swap(reordered, 0, 10);

        DeployedModelInfo invalid =
                new DeployedModelInfo(

                        valid.model_key(),
                        valid.model_name(),
                        valid.algorithm(),
                        valid.model_version(),
                        valid.training_dataset(),
                        valid.number_of_features(),
                        valid.classification_threshold(),
                        valid.metric_schema_version(),
                        valid.artifact_reference(),
                        valid.artifact_sha256(),
                        valid.config_sha256(),
                        reordered,
                        valid.class_labels()
                );

        assertThrows(
                RestClientException.class,
                () -> ModelMetadataValidator.validate(invalid)
        );
    }
}
