
package com.sdp.backend.dto.analysis;

import com.sdp.backend.dto.ml.PredictionRequest;

public record AnalysisExecutionContext(

        Long analysisId,

        ModelIdentity modelIdentity,

        PredictionRequest predictionRequest

) {
}
