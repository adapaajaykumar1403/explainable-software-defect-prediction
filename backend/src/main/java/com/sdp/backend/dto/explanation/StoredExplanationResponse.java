
package com.sdp.backend.dto.explanation;

import java.time.Instant;
import java.util.List;

public record StoredExplanationResponse(

        Long id,

        Long analysis_id,

        Long prediction_id,

        Long component_id,

        String component,

        String model_name,

        String model_version,

        double classification_threshold,

        double defect_probability,

        int predicted_defect,

        String prediction_label,

        Integer actual_defect_label,

        double base_value,

        double reconstructed_value,

        String output_space,

        boolean explanation_valid,

        String explainer_method,

        String explainer_version,

        String explanation_schema_version,

        int number_of_features,

        Instant created_at,

        List<StoredShapContributionResponse>
        feature_contributions

) {
}
