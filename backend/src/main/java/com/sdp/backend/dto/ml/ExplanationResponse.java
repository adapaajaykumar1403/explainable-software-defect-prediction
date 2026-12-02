
package com.sdp.backend.dto.ml;

import java.util.List;

public record ExplanationResponse(

        String component,

        double defect_probability,

        int predicted_defect,

        String prediction_label,

        String model_name,

        double classification_threshold,

        double base_value,

        double reconstructed_probability,

        boolean explanation_valid,

        List<FeatureContribution> feature_contributions

) {}
