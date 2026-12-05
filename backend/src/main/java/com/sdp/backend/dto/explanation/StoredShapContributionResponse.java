package com.sdp.backend.dto.explanation;

public record StoredShapContributionResponse(

        String feature,

        double feature_value,

        double shap_value,

        double absolute_shap,

        String impact

) {
}