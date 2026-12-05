package com.sdp.backend.util;

import com.sdp.backend.dto.explanation.*;

import com.sdp.backend.entity.AnalysisRun;
import com.sdp.backend.entity.AnalysisStatus;
import com.sdp.backend.entity.Dataset;
import com.sdp.backend.entity.MlAlgorithm;
import com.sdp.backend.entity.MlModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalImportanceValidatorTest {

    private AnalysisRun analysis;

    private MlModel model;

    private Dataset dataset;

    @BeforeEach
    void setUp() {

        analysis = mock(AnalysisRun.class);

        model = mock(MlModel.class);

        dataset = mock(Dataset.class);

        when(analysis.getStatus())
                .thenReturn(AnalysisStatus.COMPLETED);

        when(analysis.getModel())
                .thenReturn(model);

        when(analysis.getDataset())
                .thenReturn(dataset);

        when(analysis.getTotalComponents())
                .thenReturn(745);

        when(model.getAlgorithm())
                .thenReturn(MlAlgorithm.RANDOM_FOREST);

        when(model.getModelName())
                .thenReturn("Random Forest");

        when(model.getTrainingDataset())
                .thenReturn("ant-1.7");

        when(model.getNumberOfFeatures())
                .thenReturn(20);

        when(model.getMetricSchemaVersion())
                .thenReturn(MetricSchema.VERSION);

        when(dataset.getMetricSchemaVersion())
                .thenReturn(MetricSchema.VERSION);
    }

    private ExplanationMetadata validMetadata() {

        return new ExplanationMetadata(

                "TreeExplainer",

                "0.54.1",

                "PROBABILITY",

                "shap-probability-v1"
        );
    }

    private List<VerifiedGlobalFeatureImportance>
    validItems() {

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

        return items;
    }

    private VerifiedGlobalImportance verified(
            List<VerifiedGlobalFeatureImportance> items
    ) {

        return verified(

                validMetadata(),

                "Random Forest",

                "ant-1.7",

                745,

                20,

                "Mean Absolute SHAP",

                items
        );
    }

    private VerifiedGlobalImportance verified(

            ExplanationMetadata metadata,

            String modelName,

            String trainingDataset,

            Integer totalComponents,

            Integer numberOfFeatures,

            String importanceMethod,

            List<VerifiedGlobalFeatureImportance> items

    ) {

        return new VerifiedGlobalImportance(

                metadata,

                new VerifiedGlobalImportanceResponse(

                        modelName,

                        trainingDataset,

                        totalComponents,

                        numberOfFeatures,

                        importanceMethod,

                        items
                )
        );
    }

    private void assertRejected(
            VerifiedGlobalImportance response
    ) {

        assertThrows(

                RestClientException.class,

                () -> GlobalImportanceValidator.validate(
                        analysis,
                        response
                )
        );
    }

    @Test
    void shouldAcceptValidGlobalImportance() {

        assertDoesNotThrow(

                () -> GlobalImportanceValidator.validate(

                        analysis,

                        verified(validItems())
                )
        );
    }

    @Test
    void shouldRejectNullResponse() {

        assertRejected(null);
    }

    @Test
    void shouldRejectIncompleteAnalysis() {

        when(analysis.getStatus())
                .thenReturn(AnalysisStatus.RUNNING);

        assertRejected(verified(validItems()));
    }

    @Test
    void shouldRejectFailedAnalysis() {

        when(analysis.getStatus())
                .thenReturn(AnalysisStatus.FAILED);

        assertRejected(verified(validItems()));
    }

    @Test
    void shouldRejectMissingFeature() {

        var items = validItems();

        items.remove(19);

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectExtraFeature() {

        var items = validItems();

        items.add(

                new VerifiedGlobalFeatureImportance(
                        21,
                        "extra",
                        0.001
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectDuplicateFeature() {

        var items = validItems();

        items.set(
                1,
                new VerifiedGlobalFeatureImportance(
                        2,
                        items.get(0).feature(),
                        0.019
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectUnknownFeature() {

        var items = validItems();

        items.set(
                0,
                new VerifiedGlobalFeatureImportance(
                        1,
                        "unknown_metric",
                        0.02
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectDuplicateRank() {

        var items = validItems();

        items.set(
                1,
                new VerifiedGlobalFeatureImportance(
                        1,
                        items.get(1).feature(),
                        0.019
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectIncorrectRankingOrder() {

        var items = validItems();

        items.set(
                1,
                new VerifiedGlobalFeatureImportance(
                        2,
                        items.get(1).feature(),
                        0.5
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectNegativeImportance() {

        var items = validItems();

        items.set(
                19,
                new VerifiedGlobalFeatureImportance(
                        20,
                        items.get(19).feature(),
                        -0.01
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectNaNImportance() {

        var items = validItems();

        items.set(
                0,
                new VerifiedGlobalFeatureImportance(
                        1,
                        items.get(0).feature(),
                        Double.NaN
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectInfiniteImportance() {

        var items = validItems();

        items.set(
                0,
                new VerifiedGlobalFeatureImportance(
                        1,
                        items.get(0).feature(),
                        Double.POSITIVE_INFINITY
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldRejectNullImportance() {

        var items = validItems();

        items.set(
                0,
                new VerifiedGlobalFeatureImportance(
                        1,
                        items.get(0).feature(),
                        null
                )
        );

        assertRejected(verified(items));
    }

    @Test
    void shouldAcceptZeroImportance() {

        var items = validItems();

        items.set(
                19,
                new VerifiedGlobalFeatureImportance(
                        20,
                        items.get(19).feature(),
                        0.0
                )
        );

        assertDoesNotThrow(

                () -> GlobalImportanceValidator.validate(
                        analysis,
                        verified(items)
                )
        );
    }

    @Test
    void shouldAcceptEqualImportanceValues() {

        var items = validItems();

        items.set(
                1,
                new VerifiedGlobalFeatureImportance(
                        2,
                        items.get(1).feature(),
                        items.get(0).mean_absolute_shap()
                )
        );

        assertDoesNotThrow(

                () -> GlobalImportanceValidator.validate(
                        analysis,
                        verified(items)
                )
        );
    }

    @Test
    void shouldRejectWrongComponentCount() {

        assertRejected(

                verified(

                        validMetadata(),

                        "Random Forest",

                        "ant-1.7",

                        744,

                        20,

                        "Mean Absolute SHAP",

                        validItems()
                )
        );
    }

    @Test
    void shouldRejectWrongFeatureCount() {

        assertRejected(

                verified(

                        validMetadata(),

                        "Random Forest",

                        "ant-1.7",

                        745,

                        19,

                        "Mean Absolute SHAP",

                        validItems()
                )
        );
    }

    @Test
    void shouldRejectWrongModelName() {

        assertRejected(

                verified(

                        validMetadata(),

                        "XGBoost",

                        "ant-1.7",

                        745,

                        20,

                        "Mean Absolute SHAP",

                        validItems()
                )
        );
    }

    @Test
    void shouldRejectWrongTrainingDataset() {

        assertRejected(

                verified(

                        validMetadata(),

                        "Random Forest",

                        "camel-1.6",

                        745,

                        20,

                        "Mean Absolute SHAP",

                        validItems()
                )
        );
    }

    @Test
    void shouldRejectWrongImportanceMethod() {

        assertRejected(

                verified(

                        validMetadata(),

                        "Random Forest",

                        "ant-1.7",

                        745,

                        20,

                        "Mean Signed SHAP",

                        validItems()
                )
        );
    }

    @Test
    void shouldRejectWrongOutputSpace() {

        ExplanationMetadata metadata =
                new ExplanationMetadata(

                        "TreeExplainer",

                        "0.54.1",

                        "LOG_ODDS",

                        "shap-probability-v1"
                );

        assertRejected(

                verified(

                        metadata,

                        "Random Forest",

                        "ant-1.7",

                        745,

                        20,

                        "Mean Absolute SHAP",

                        validItems()
                )
        );
    }

    @Test
    void shouldRejectWrongExplanationSchema() {

        ExplanationMetadata metadata =
                new ExplanationMetadata(

                        "TreeExplainer",

                        "0.54.1",

                        "PROBABILITY",

                        "unsupported-v2"
                );

        assertRejected(

                verified(

                        metadata,

                        "Random Forest",

                        "ant-1.7",

                        745,

                        20,

                        "Mean Absolute SHAP",

                        validItems()
                )
        );
    }

    @Test
    void shouldRejectWrongModelMetricSchema() {

        when(model.getMetricSchemaVersion())
                .thenReturn("unsupported-schema");

        assertRejected(verified(validItems()));
    }

    @Test
    void shouldRejectWrongDatasetMetricSchema() {

        when(dataset.getMetricSchemaVersion())
                .thenReturn("unsupported-schema");

        assertRejected(verified(validItems()));
    }
}