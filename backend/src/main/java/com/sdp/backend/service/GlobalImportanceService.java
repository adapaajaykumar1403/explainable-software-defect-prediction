package com.sdp.backend.service;

import com.sdp.backend.client.MlServiceClient;

import com.sdp.backend.dto.explanation.*;

import org.springframework.stereotype.Service;

@Service
public class GlobalImportanceService {

    private final GlobalImportanceTransactionService
            transactionService;

    private final MlServiceClient
            mlServiceClient;

    public GlobalImportanceService(

            GlobalImportanceTransactionService transactionService,

            MlServiceClient mlServiceClient

    ) {

        this.transactionService =
                transactionService;

        this.mlServiceClient =
                mlServiceClient;
    }

    public GlobalImportanceGenerationResponse
    generateGlobalImportance(Long analysisId) {

        // Transaction 1.

        GlobalImportanceExecutionContext context =
                transactionService
                        .prepareGlobalImportance(
                                analysisId
                        );

        // Cache hit: no FastAPI request.

        if (context.cachedImportance() != null) {

            return new GlobalImportanceGenerationResponse(

                    false,

                    "Existing cached global importance returned",

                    context.cachedImportance()
            );
        }

        // No database transaction during computation.

        VerifiedGlobalImportance verified =
                mlServiceClient.globalImportanceVerified(

                        context.request(),

                        context.modelIdentity()
                );

        // Transaction 2.

        return transactionService
                .saveOrReuseGlobalImportance(

                        context,

                        verified
                );
    }

    public StoredGlobalImportanceResponse
    getCachedGlobalImportance(Long analysisId) {

        return transactionService
                .getCachedGlobalImportance(
                        analysisId
                );
    }
}