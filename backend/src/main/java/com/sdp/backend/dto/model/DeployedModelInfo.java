package com.sdp.backend.dto.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DeployedModelInfo(

        String model_key,

        String model_name,

        String algorithm,

        String model_version,

        String training_dataset,

        Integer number_of_features,

        Double classification_threshold,

        String metric_schema_version,

        String artifact_reference,

        String artifact_sha256,

        String config_sha256,

        List<String> features,

        Map<String, String> class_labels

) {
}