
package com.sdp.backend.service;

import com.sdp.backend.client.MlServiceClient;

import com.sdp.backend.dto.analysis.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class AnalysisService {

    private static final Logger log =
            LoggerFactory.getLogger(
                    AnalysisService.class
            );

    private final AnalysisTransactionService
            transactionService;

    private final MlServiceClient mlServiceClient;

    public AnalysisService(
            AnalysisTransactionService transactionService,
            MlServiceClient mlServiceClient
    ) {

        this.transactionService = transactionService;

        this.mlServiceClient = mlServiceClient;
    }


    public AnalysisResponse executeAnalysis(
            Long datasetId,
            Long modelId
    ) {

        long started = System.nanoTime();

        // Transaction 1:
        // Create and commit the RUNNING analysis.

        AnalysisExecutionContext context =
                transactionService.startAnalysis(
                        datasetId,
                        modelId
                );

        Long analysisId = context.analysisId();

        try {

            // No database transaction:
            // Execute the remote ML request.

            VerifiedPrioritizationResponse response =
                    mlServiceClient.prioritizeVerified(

                            context.predictionRequest(),

                            context.modelIdentity()
                    );

            // Transaction 2:
            // Validate and persist all predictions.

            return transactionService.completeAnalysis(

                    analysisId,

                    response,

                    elapsedMilliseconds(started)
            );

        } catch (RuntimeException exception) {

            String failureReason =
                    determineFailureReason(exception);

            log.error(
                    "Analysis {} failed",
                    analysisId,
                    exception
            );

            try {

                // Separate transaction:
                // Preserve failure history.

                transactionService.failAnalysis(

                        analysisId,

                        failureReason,

                        elapsedMilliseconds(started)
                );

            } catch (RuntimeException persistenceError) {

                log.error(
                        "Unable to record failure for analysis {}",
                        analysisId,
                        persistenceError
                );

                exception.addSuppressed(
                        persistenceError
                );
            }

            throw exception;
        }
    }


    public AnalysisResponse getAnalysis(
            Long analysisId
    ) {

        return transactionService.getAnalysis(
                analysisId
        );
    }


    public List<AnalysisResponse> getDatasetAnalyses(
            Long datasetId
    ) {

        return transactionService.getDatasetAnalyses(
                datasetId
        );
    }


    public List<StoredPredictionResponse> getPredictions(
            Long analysisId
    ) {

        return transactionService.getPredictions(
                analysisId
        );
    }


    public List<StoredPredictionResponse> getRankings(
            Long analysisId
    ) {

        return transactionService.getRankings(
                analysisId
        );
    }


    private long elapsedMilliseconds(long started) {

        return TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - started
        );
    }


    private String determineFailureReason(
            RuntimeException exception
    ) {

        if (exception instanceof ResourceAccessException) {

            Throwable cause = exception;

            while (cause != null) {

                if (cause instanceof SocketTimeoutException
                        || cause instanceof HttpTimeoutException) {

                    return "ML service request timed out";
                }

                cause = cause.getCause();
            }

            return "ML service unavailable";
        }

        if (exception instanceof RestClientException) {

            return "ML inference or response validation failed";
        }

        return "Analysis execution or persistence failed";
    }
}
