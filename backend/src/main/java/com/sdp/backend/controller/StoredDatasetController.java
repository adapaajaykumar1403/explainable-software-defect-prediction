
package com.sdp.backend.controller;

import com.sdp.backend.dto.dataset.StoredDatasetResponse;
import com.sdp.backend.dto.dataset.StoredComponentResponse;

import com.sdp.backend.service.DatasetPersistenceService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/datasets")
public class StoredDatasetController {

    private final DatasetPersistenceService
            datasetPersistenceService;

    public StoredDatasetController(
            DatasetPersistenceService datasetPersistenceService
    ) {

        this.datasetPersistenceService =
                datasetPersistenceService;
    }


    @GetMapping("/{id}")
    public StoredDatasetResponse getDataset(
            @PathVariable("id") Long datasetId
    ) {

        return datasetPersistenceService
                .getDataset(datasetId);
    }


    @GetMapping("/{id}/components")
    public List<StoredComponentResponse> getComponents(
            @PathVariable("id") Long datasetId
    ) {

        return datasetPersistenceService
                .getDatasetComponents(datasetId);
    }
}
