
package com.sdp.backend.controller;

import com.sdp.backend.client.MlServiceClient;
import com.sdp.backend.dto.ml.PredictionRequest;
import com.sdp.backend.dto.ml.PredictionResponse;
import com.sdp.backend.service.PredictionService;
import com.sdp.backend.dto.ml.PrioritizationResponse;
import com.sdp.backend.dto.ml.ExplanationRequest;
import com.sdp.backend.dto.ml.ExplanationResponse;
import com.sdp.backend.dto.ml.GlobalImportanceResponse;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ml")
public class MlController {

    private final MlServiceClient mlServiceClient;

    private final PredictionService predictionService;

    public MlController(
            MlServiceClient mlServiceClient,
            PredictionService predictionService
    ) {
        this.mlServiceClient = mlServiceClient;
        this.predictionService = predictionService;
    }

    @GetMapping("/health")
    public Map<String, Object> getMlHealth() {

        return mlServiceClient.getHealth();
    }

    @GetMapping("/model-info")
    public Map<String, Object> getModelInfo() {

        return mlServiceClient.getModelInfo();
    }

    @PostMapping("/predict")
    public PredictionResponse predict(
            @Valid @RequestBody PredictionRequest request
    ) {

        return predictionService.predict(request);
    }


    @PostMapping("/prioritize")
    public PrioritizationResponse prioritize(
            @Valid @RequestBody PredictionRequest request
    ) {

        return predictionService.prioritize(request);
    }


    @PostMapping("/explain")
    public ExplanationResponse explain(
            @Valid @RequestBody ExplanationRequest request
    ) {

        return predictionService.explain(request);
    }


    @PostMapping("/global-importance")
    public GlobalImportanceResponse globalImportance(
            @Valid @RequestBody PredictionRequest request
    ) {

        return predictionService.globalImportance(request);
    }


}
