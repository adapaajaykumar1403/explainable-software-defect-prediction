
package com.sdp.backend.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.sdp.backend.dto.ml.PrioritizationResponse;
import com.sdp.backend.dto.ml.ExplanationRequest;
import com.sdp.backend.dto.ml.ExplanationResponse;
import com.sdp.backend.dto.ml.GlobalImportanceResponse;

import com.sdp.backend.dto.ml.PredictionRequest;
import com.sdp.backend.dto.ml.PredictionResponse;
import org.springframework.http.MediaType;

import java.util.Map;

@Component
public class MlServiceClient {

    private final RestClient mlRestClient;

    public MlServiceClient(RestClient mlRestClient) {

        this.mlRestClient = mlRestClient;
    }

    public Map<String, Object> getHealth() {

        return mlRestClient.get()
                .uri("/health")
                .retrieve()
                .body(
                        new ParameterizedTypeReference<
                                Map<String, Object>>() {}
                );
    }

    public Map<String, Object> getModelInfo() {

        return mlRestClient.get()
                .uri("/model-info")
                .retrieve()
                .body(
                        new ParameterizedTypeReference<
                                Map<String, Object>>() {}
                );
    }


    public PredictionResponse predict(
            PredictionRequest predictionRequest
    ) {

        return mlRestClient.post()
                .uri("/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .body(predictionRequest)
                .retrieve()
                .body(PredictionResponse.class);
    }


    public PrioritizationResponse prioritize(
            PredictionRequest request
    ) {

        return mlRestClient.post()
                .uri("/prioritize")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(PrioritizationResponse.class);
    }


    public ExplanationResponse explain(
            ExplanationRequest request
    ) {

        return mlRestClient.post()
                .uri("/explain")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ExplanationResponse.class);
    }


    public GlobalImportanceResponse globalImportance(
            PredictionRequest request
    ) {

        return mlRestClient.post()
                .uri("/global-importance")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(GlobalImportanceResponse.class);
    }


}
