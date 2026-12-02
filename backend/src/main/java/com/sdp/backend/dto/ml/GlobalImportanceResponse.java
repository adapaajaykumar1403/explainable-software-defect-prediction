
package com.sdp.backend.dto.ml;

import java.util.List;

public record GlobalImportanceResponse(

        String model_name,

        String training_dataset,

        int total_components,

        int number_of_features,

        String importance_method,

        List<GlobalFeatureImportance> feature_importance

) {}
