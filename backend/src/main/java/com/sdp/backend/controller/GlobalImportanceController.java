package com.sdp.backend.controller;

import com.sdp.backend.dto.explanation
        .GlobalImportanceGenerationResponse;

import com.sdp.backend.dto.explanation
        .StoredGlobalImportanceResponse;

import com.sdp.backend.service.GlobalImportanceService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        "/api/analyses/{analysisId}/global-importance"
)
public class GlobalImportanceController {

    private final GlobalImportanceService
            globalImportanceService;

    public GlobalImportanceController(

            GlobalImportanceService globalImportanceService

    ) {

        this.globalImportanceService =
                globalImportanceService;
    }

    @PostMapping
    public ResponseEntity<GlobalImportanceGenerationResponse>
    generateGlobalImportance(

            @PathVariable("analysisId")
            Long analysisId

    ) {

        GlobalImportanceGenerationResponse response =
                globalImportanceService
                        .generateGlobalImportance(
                                analysisId
                        );

        HttpStatus status =
                response.newly_generated()

                        ? HttpStatus.CREATED

                        : HttpStatus.OK;

        return ResponseEntity

                .status(status)

                .body(response);
    }

    @GetMapping
    public StoredGlobalImportanceResponse
    getCachedGlobalImportance(

            @PathVariable("analysisId")
            Long analysisId

    ) {

        return globalImportanceService
                .getCachedGlobalImportance(
                        analysisId
                );
    }
}