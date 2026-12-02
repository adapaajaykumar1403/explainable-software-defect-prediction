
package com.sdp.backend.controller;

import com.sdp.backend.dto.dataset.DatasetPreviewResponse;
import com.sdp.backend.dto.dataset.ParsedDataset;

import com.sdp.backend.dto.ml.PredictionRequest;
import com.sdp.backend.dto.ml.PredictionResponse;
import com.sdp.backend.dto.ml.PrioritizationResponse;
import com.sdp.backend.dto.ml.GlobalImportanceResponse;

import com.sdp.backend.service.CsvProcessingService;
import com.sdp.backend.service.PredictionService;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/datasets")
public class DatasetController {

    private final CsvProcessingService
            csvProcessingService;

    private final PredictionService
            predictionService;

    public DatasetController(
            CsvProcessingService csvProcessingService,
            PredictionService predictionService
    ) {

        this.csvProcessingService =
                csvProcessingService;

        this.predictionService =
                predictionService;
    }

    @PostMapping(
            value = "/preview",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public DatasetPreviewResponse preview(
            @RequestParam("file") MultipartFile file
    ) {

        return csvProcessingService.preview(file);
    }

    @PostMapping(
            value = "/predict",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public PredictionResponse predict(
            @RequestParam("file") MultipartFile file
    ) {

        ParsedDataset dataset =
                csvProcessingService.parse(file);

        PredictionRequest request =
                new PredictionRequest(
                        dataset.components()
                );

        return predictionService.predict(request);
    }

    @PostMapping(
            value = "/prioritize",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public PrioritizationResponse prioritize(
            @RequestParam("file") MultipartFile file
    ) {

        ParsedDataset dataset =
                csvProcessingService.parse(file);

        PredictionRequest request =
                new PredictionRequest(
                        dataset.components()
                );

        return predictionService.prioritize(request);
    }

    @PostMapping(
            value = "/global-importance",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public GlobalImportanceResponse globalImportance(
            @RequestParam("file") MultipartFile file
    ) {

        ParsedDataset dataset =
                csvProcessingService.parse(file);

        PredictionRequest request =
                new PredictionRequest(
                        dataset.components()
                );

        return predictionService.globalImportance(
                request
        );
    }
}
