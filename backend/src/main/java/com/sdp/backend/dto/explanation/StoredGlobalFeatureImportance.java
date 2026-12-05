package com.sdp.backend.dto.explanation;

import java.time.Instant;

public record StoredGlobalFeatureImportance(

        Long importance_id,

        int rank,

        String feature,

        double mean_absolute_shap,

        Instant created_at

) {
}