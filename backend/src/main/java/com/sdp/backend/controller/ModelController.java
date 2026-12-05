
package com.sdp.backend.controller;

import com.sdp.backend.dto.model.ModelResponse;
import com.sdp.backend.dto.model.ModelSyncResponse;

import com.sdp.backend.service.ModelRegistryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/models")
public class ModelController {

    private final ModelRegistryService
            modelRegistryService;

    public ModelController(
            ModelRegistryService modelRegistryService
    ) {

        this.modelRegistryService =
                modelRegistryService;
    }

    @PostMapping("/sync")
    public ResponseEntity<ModelSyncResponse>
    synchronizeModel() {

        ModelSyncResponse response =
                modelRegistryService.synchronizeModel();

        HttpStatus status =
                response.newly_registered()
                        ? HttpStatus.CREATED
                        : HttpStatus.OK;

        return ResponseEntity
                .status(status)
                .body(response);
    }

    @GetMapping
    public List<ModelResponse> getAllModels() {

        return modelRegistryService.getAllModels();
    }

    @GetMapping("/{id}")
    public ModelResponse getModel(
            @PathVariable("id") Long id
    ) {

        return modelRegistryService.getModel(id);
    }
}
