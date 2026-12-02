
package com.sdp.backend.dto.ml;

public record GlobalFeatureImportance(

        int rank,

        String feature,

        double mean_absolute_shap

) {}
