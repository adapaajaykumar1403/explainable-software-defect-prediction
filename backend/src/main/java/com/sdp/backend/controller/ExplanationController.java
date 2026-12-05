
package com.sdp.backend.controller;

import com.sdp.backend.dto.explanation.ExplanationGenerationResponse;
import com.sdp.backend.dto.explanation.StoredExplanationResponse;

import com.sdp.backend.service.ExplanationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analyses/{analysisId}")
public class ExplanationController {

    private final ExplanationService explanationService;

    public ExplanationController(
            ExplanationService explanationService
    ) {

        this.explanationService = explanationService;
    }

    @PostMapping(
            "/predictions/{predictionId}/explanation"
    )
    public ResponseEntity<ExplanationGenerationResponse>
    generateExplanation(

            @PathVariable("analysisId") Long analysisId,

            @PathVariable("predictionId") Long predictionId
    ) {

        ExplanationGenerationResponse response =
                explanationService.generateExplanation(

                        analysisId,

                        predictionId
                );

        HttpStatus status =
                response.newly_generated()
                        ? HttpStatus.CREATED
                        : HttpStatus.OK;

        return ResponseEntity
                .status(status)
                .body(response);
    }

    @GetMapping(
            "/predictions/{predictionId}/explanation"
    )
    public StoredExplanationResponse getCachedExplanation(

            @PathVariable("analysisId") Long analysisId,

            @PathVariable("predictionId") Long predictionId
    ) {

        return explanationService.getCachedExplanation(

                analysisId,

                predictionId
        );
    }

    @GetMapping("/explanations")
    public List<StoredExplanationResponse> getAnalysisExplanations(

            @PathVariable("analysisId") Long analysisId
    ) {

        return explanationService.getAnalysisExplanations(
                analysisId
        );
    }
}
