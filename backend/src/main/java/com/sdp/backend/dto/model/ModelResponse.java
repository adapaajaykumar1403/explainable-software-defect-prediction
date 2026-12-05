package com.sdp.backend.dto.model;

import java.time.Instant;

public record ModelResponse(

        Long id,

        String model_key,

        String model_name,

        String algorithm,

        String model_version,

        String training_dataset,

        int number_of_features,

        double classification_threshold,

        String metric_schema_version,

        String artifact_reference,

        String artifact_sha256,

        String config_sha256,

        boolean is_active,

        Instant created_at

) {
}