
package com.sdp.backend.integration;

import com.sdp.backend.dto.model.DeployedModelInfo;
import com.sdp.backend.dto.analysis.VerifiedPrioritizationResponse;
import com.sdp.backend.dto.analysis.VerifiedPrioritizationResult;

import java.util.List;
import java.util.Map;

public final class ModelAnalysisTestFixtures {

    private ModelAnalysisTestFixtures() {
    }

    public static final List<String> FEATURES =
            List.of(
                    "wmc", "dit", "noc", "cbo", "rfc",
                    "lcom", "ca", "ce", "npm", "lcom3",
                    "loc", "dam", "moa", "mfa", "cam",
                    "ic", "cbm", "amc", "max_cc", "avg_cc"
            );

    public static DeployedModelInfo validModel() {

        return model(
                "test-1.0.0",
                "a".repeat(64),
                "b".repeat(64),
                0.40
        );
    }

    public static DeployedModelInfo model(
            String version,
            String artifactHash,
            String configHash,
            Double threshold
    ) {

        return new DeployedModelInfo(

                "random_forest",

                "Random Forest",

                "RANDOM_FOREST",

                version,

                "synthetic-test-dataset",

                20,

                threshold,

                "promise-20-v1",

                "models/test_model.pkl",

                artifactHash,

                configHash,

                FEATURES,

                Map.of(
                        "0", "Non-defective",
                        "1", "Defective"
                )
        );
    }

    public static VerifiedPrioritizationResponse
    validPrioritization() {

        return new VerifiedPrioritizationResponse(

                "Random Forest",

                0.40,

                2,

                1,

                1,

                List.of(

                        new VerifiedPrioritizationResult(
                                "com.example.ClassB",
                                0.85,
                                1,
                                "Defective",
                                1
                        ),

                        new VerifiedPrioritizationResult(
                                "com.example.ClassA",
                                0.20,
                                0,
                                "Non-defective",
                                2
                        )
                )
        );
    }
}
