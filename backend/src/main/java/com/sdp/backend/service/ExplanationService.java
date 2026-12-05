
package com.sdp.backend.service;

import com.sdp.backend.client.MlServiceClient;

import com.sdp.backend.dto.explanation.*;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExplanationService {

    private final ExplanationTransactionService
            transactionService;

    private final MlServiceClient
            mlServiceClient;

    public ExplanationService(
            ExplanationTransactionService transactionService,

            MlServiceClient mlServiceClient
    ) {

        this.transactionService = transactionService;

        this.mlServiceClient = mlServiceClient;
    }

    public ExplanationGenerationResponse generateExplanation(
            Long analysisId,
            Long predictionId
    ) {

        // Transaction 1:
        // Check cache and prepare original metrics.

        ExplanationExecutionContext context =
                transactionService.prepareExplanation(

                        analysisId,

                        predictionId
                );

        // Cache hit: no remote ML request.

        if (context.cachedExplanation() != null) {

            return new ExplanationGenerationResponse(

                    false,

                    "Existing cached explanation returned",

                    context.cachedExplanation()
            );
        }

        // No open database transaction:
        // Calculate SHAP through FastAPI.

        VerifiedExplanation explanation =
                mlServiceClient.explainVerified(

                        context.request(),

                        context.modelIdentity()
                );

        // Transaction 2:
        // Lock prediction, validate and persist.

        return transactionService.saveOrReuseExplanation(

                analysisId,

                predictionId,

                explanation
        );
    }

    public StoredExplanationResponse getCachedExplanation(
            Long analysisId,
            Long predictionId
    ) {

        return transactionService.getCachedExplanation(

                analysisId,

                predictionId
        );
    }

    public List<StoredExplanationResponse> getAnalysisExplanations(
            Long analysisId
    ) {

        return transactionService.getAnalysisExplanations(
                analysisId
        );
    }
}
