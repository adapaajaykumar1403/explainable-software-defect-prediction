package com.sdp.backend.dto.explanation;

import java.util.List;

public record VerifiedExplanationResponse(

        String component,

        Double defect_probability,

        Integer predicted_defect,

        String prediction_label,

        String model_name,

        Double classification_threshold,

        Double base_value,

        Double reconstructed_probability,

        Boolean explanation_valid,

        List<VerifiedFeatureContribution>
        feature_contributions

) {
}