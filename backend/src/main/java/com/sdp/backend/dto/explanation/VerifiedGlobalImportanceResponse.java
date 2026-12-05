package com.sdp.backend.dto.explanation;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record VerifiedGlobalImportanceResponse(

        @JsonProperty(
                value = "model_name",
                required = true
        )
        String model_name,

        @JsonProperty(
                value = "training_dataset",
                required = true
        )
        String training_dataset,

        @JsonProperty(
                value = "total_components",
                required = true
        )
        Integer total_components,

        @JsonProperty(
                value = "number_of_features",
                required = true
        )
        Integer number_of_features,

        @JsonProperty(
                value = "importance_method",
                required = true
        )
        String importance_method,

        @JsonProperty(
                value = "feature_importance",
                required = true
        )
        List<VerifiedGlobalFeatureImportance>
        feature_importance

) {
}