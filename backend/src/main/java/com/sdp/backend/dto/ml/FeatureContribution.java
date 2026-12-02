
package com.sdp.backend.dto.ml;

public record FeatureContribution(

        String feature,

        double feature_value,

        double shap_value,

        double absolute_shap,

        String impact

) {}
