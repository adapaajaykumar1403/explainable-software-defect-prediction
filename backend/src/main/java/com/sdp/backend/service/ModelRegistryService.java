
package com.sdp.backend.service;

import com.sdp.backend.client.MlServiceClient;

import com.sdp.backend.dto.model.DeployedModelInfo;
import com.sdp.backend.dto.model.ModelResponse;
import com.sdp.backend.dto.model.ModelSyncResponse;

import com.sdp.backend.util.ModelMetadataValidator;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelRegistryService {

    private final MlServiceClient mlServiceClient;

    private final ModelRegistryTransactionService
            transactionService;

    public ModelRegistryService(
            MlServiceClient mlServiceClient,
            ModelRegistryTransactionService transactionService
    ) {

        this.mlServiceClient = mlServiceClient;

        this.transactionService = transactionService;
    }

    public ModelSyncResponse synchronizeModel() {

        // 1. Communicate with FastAPI.

        DeployedModelInfo deployedModel =
                mlServiceClient.getDeployedModelInfo();

        // 2. Validate the upstream response.

        ModelMetadataValidator.validate(
                deployedModel
        );

        // 3. Register or verify inside a transaction.

        return transactionService.registerOrVerify(
                deployedModel
        );
    }

    public List<ModelResponse> getAllModels() {

        return transactionService.getAllModels();
    }

    public ModelResponse getModel(Long id) {

        return transactionService.getModel(id);
    }
}
