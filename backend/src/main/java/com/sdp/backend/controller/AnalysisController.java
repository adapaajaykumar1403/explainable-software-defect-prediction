
package com.sdp.backend.controller;

import com.sdp.backend.dto.analysis.*;

import com.sdp.backend.service.AnalysisService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(
            AnalysisService analysisService
    ) {

        this.analysisService = analysisService;
    }


    @PostMapping("/datasets/{id}/analyses")
    public ResponseEntity<AnalysisResponse>
    executeAnalysis(

            @PathVariable("id") Long datasetId,

            @Valid @RequestBody CreateAnalysisRequest request
    ) {

        AnalysisResponse response =
                analysisService.executeAnalysis(

                        datasetId,

                        request.model_id()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping("/datasets/{id}/analyses")
    public List<AnalysisResponse> getDatasetAnalyses(
            @PathVariable("id") Long datasetId
    ) {

        return analysisService.getDatasetAnalyses(
                datasetId
        );
    }


    @GetMapping("/analyses/{id}")
    public AnalysisResponse getAnalysis(
            @PathVariable("id") Long analysisId
    ) {

        return analysisService.getAnalysis(
                analysisId
        );
    }


    @GetMapping("/analyses/{id}/predictions")
    public List<StoredPredictionResponse> getPredictions(
            @PathVariable("id") Long analysisId
    ) {

        return analysisService.getPredictions(
                analysisId
        );
    }


    @GetMapping("/analyses/{id}/rankings")
    public List<StoredPredictionResponse> getRankings(
            @PathVariable("id") Long analysisId
    ) {

        return analysisService.getRankings(
                analysisId
        );
    }
}


