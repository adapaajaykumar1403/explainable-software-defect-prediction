package com.sdp.backend.dto.explanation;

import com.fasterxml.jackson.annotation.JsonProperty;

public record VerifiedGlobalFeatureImportance(

        @JsonProperty(value = "rank", required = true)
        Integer rank,

        @JsonProperty(value = "feature", required = true)
        String feature,

        @JsonProperty(
                value = "mean_absolute_shap",
                required = true
        )
        Double mean_absolute_shap

) {
}