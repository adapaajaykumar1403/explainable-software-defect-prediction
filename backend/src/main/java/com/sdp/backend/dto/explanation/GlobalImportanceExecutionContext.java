package com.sdp.backend.dto.explanation;

import com.sdp.backend.dto.analysis.ModelIdentity;
import com.sdp.backend.dto.ml.PredictionRequest;

public record GlobalImportanceExecutionContext(

        Long analysisId,

        Long datasetId,

        Long modelId,

        String datasetSha256,

        double classificationThreshold,

        ModelIdentity modelIdentity,

        PredictionRequest request,

        StoredGlobalImportanceResponse cachedImportance

) {
}