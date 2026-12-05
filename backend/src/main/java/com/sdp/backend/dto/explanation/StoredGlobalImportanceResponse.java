package com.sdp.backend.dto.explanation;

import java.util.List;

public record StoredGlobalImportanceResponse(

        Long analysis_id,

        Long dataset_id,

        Long model_id,

        String model_name,

        String model_version,

        String training_dataset,

        double classification_threshold,

        int total_components,

        int number_of_features,

        String importance_method,

        String output_space,

        String explainer_method,

        String explainer_version,

        String explanation_schema_version,

        List<StoredGlobalFeatureImportance>
        feature_importance

) {
}