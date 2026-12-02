
package com.sdp.backend.service;

import com.sdp.backend.client.MlServiceClient;
import com.sdp.backend.dto.ml.PredictionRequest;
import com.sdp.backend.dto.ml.PredictionResponse;
import com.sdp.backend.dto.ml.PrioritizationResponse;
import com.sdp.backend.dto.ml.ExplanationRequest;
import com.sdp.backend.dto.ml.ExplanationResponse;
import com.sdp.backend.dto.ml.GlobalImportanceResponse;

import org.springframework.stereotype.Service;

@Service
public class PredictionService {

    private final MlServiceClient mlServiceClient;

    public PredictionService(
            MlServiceClient mlServiceClient
    ) {
        this.mlServiceClient = mlServiceClient;
    }

    public PredictionResponse predict(
            PredictionRequest request
    ) {
        return mlServiceClient.predict(request);
    }

    public PrioritizationResponse prioritize(
            PredictionRequest request
    ) {
        return mlServiceClient.prioritize(request);
    }

    public ExplanationResponse explain(
            ExplanationRequest request
    ) {
        return mlServiceClient.explain(request);
    }

    public GlobalImportanceResponse globalImportance(
            PredictionRequest request
    ) {
        return mlServiceClient.globalImportance(request);
    }
}
