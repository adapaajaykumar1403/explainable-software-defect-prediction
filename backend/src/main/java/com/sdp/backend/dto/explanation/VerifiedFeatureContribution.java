package com.sdp.backend.dto.explanation;

public record VerifiedFeatureContribution(

        String feature,

        Double feature_value,

        Double shap_value,

        Double absolute_shap,

        String impact

) {
}