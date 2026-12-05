package com.sdp.backend.dto.explanation;

import com.sdp.backend.dto.analysis.ModelIdentity;
import com.sdp.backend.dto.ml.ExplanationRequest;

public record ExplanationExecutionContext(

        Long analysisId,

        Long predictionId,

        ModelIdentity modelIdentity,

        ExplanationRequest request,

        StoredExplanationResponse cachedExplanation

) {
}