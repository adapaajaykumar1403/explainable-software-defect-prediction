
package com.sdp.backend.util;

import com.sdp.backend.dto.analysis.*;
import com.sdp.backend.entity.AnalysisRun;
import com.sdp.backend.entity.DatasetComponent;

import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class AnalysisResultValidator {

    private AnalysisResultValidator() {
    }

    public static void validate(
            AnalysisRun analysis,
            List<DatasetComponent> components,
            VerifiedPrioritizationResponse response
    ) {

        if (response == null) {

            reject("ML response is missing");
        }

        int expectedCount =
                analysis.getTotalComponents();

        if (!Objects.equals(
                analysis.getModel().getModelName(),
                response.model_name()
        )) {

            reject("Model name mismatch");
        }

        Double threshold =
                response.classification_threshold();

        if (threshold == null
                || !Double.isFinite(threshold)
                || Double.compare(
                analysis.getClassificationThreshold(),
                threshold
        ) != 0) {

            reject("Classification threshold mismatch");
        }

        if (components.size() != expectedCount) {

            throw new IllegalStateException(
                    "Stored dataset component count mismatch"
            );
        }

        if (!Objects.equals(
                response.total_components(),
                expectedCount
        )) {

            reject("Total component count mismatch");
        }

        if (response.rankings() == null
                || response.rankings().size()
                != expectedCount) {

            reject("Invalid number of ranking results");
        }

        Map<String, Integer> componentOrders =
                new HashMap<>();

        for (DatasetComponent component : components) {

            componentOrders.put(
                    component.getComponentName(),
                    component.getComponentOrder()
            );
        }

        if (componentOrders.size() != expectedCount) {

            throw new IllegalStateException(
                    "Duplicate stored component identities"
            );
        }

        Set<String> seenComponents = new HashSet<>();

        int defectiveCount = 0;

        double previousProbability =
                Double.POSITIVE_INFINITY;

        int previousOrder = -1;

        for (int i = 0;
             i < response.rankings().size();
             i++) {

            VerifiedPrioritizationResult result =
                    response.rankings().get(i);

            if (result == null) {

                reject("Missing ranking result");
            }

            String component = result.component();

            if (component == null
                    || !componentOrders.containsKey(
                    component
            )) {

                reject("Unknown component in ML response");
            }

            if (!seenComponents.add(component)) {

                reject("Duplicate component prediction");
            }

            Double probability =
                    result.defect_probability();

            if (probability == null
                    || !Double.isFinite(probability)
                    || probability < 0
                    || probability > 1) {

                reject("Invalid defect probability");
            }

            Integer predictedClass =
                    result.predicted_defect();

            if (predictedClass == null
                    || (predictedClass != 0
                    && predictedClass != 1)) {

                reject("Invalid predicted defect class");
            }

            int expectedClass =
                    probability >= threshold ? 1 : 0;

            if (predictedClass != expectedClass) {

                reject("Prediction threshold mismatch");
            }

            String expectedLabel =
                    predictedClass == 1
                            ? "Defective"
                            : "Non-defective";

            if (!expectedLabel.equals(
                    result.prediction_label()
            )) {

                reject("Prediction label mismatch");
            }

            if (!Objects.equals(
                    result.risk_rank(),
                    i + 1
            )) {

                reject("Invalid or discontinuous risk ranks");
            }

            if (probability > previousProbability) {

                reject("Risk scores are not descending");
            }

            int currentOrder =
                    componentOrders.get(component);

            if (probability == previousProbability
                    && currentOrder <= previousOrder) {

                reject("Stable risk ordering violated");
            }

            previousProbability = probability;

            previousOrder = currentOrder;

            if (predictedClass == 1) {

                defectiveCount++;
            }
        }

        if (seenComponents.size() != expectedCount) {

            reject("Incomplete component predictions");
        }

        if (!Objects.equals(
                response.predicted_defective(),
                defectiveCount
        )) {

            reject("Predicted defective count mismatch");
        }

        if (!Objects.equals(
                response.predicted_non_defective(),
                expectedCount - defectiveCount
        )) {

            reject("Predicted non-defective count mismatch");
        }
    }


    private static void reject(String message) {

        throw new RestClientException(
                "Invalid ML analysis response: " + message
        );
    }
}
