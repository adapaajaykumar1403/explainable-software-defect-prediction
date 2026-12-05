package com.sdp.backend.service;

import com.sdp.backend.client.MlServiceClient;

import com.sdp.backend.dto.analysis.ModelIdentity;
import com.sdp.backend.dto.explanation.*;
import com.sdp.backend.dto.ml.PredictionRequest;

import com.sdp.backend.exception.ResourceConflictException;
import com.sdp.backend.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.web.client.RestClientException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalImportanceServiceTest {

    private GlobalImportanceTransactionService
            transactionService;

    private MlServiceClient mlServiceClient;

    private GlobalImportanceService service;

    @BeforeEach
    void setUp() {

        transactionService =
                mock(GlobalImportanceTransactionService.class);

        mlServiceClient =
                mock(MlServiceClient.class);

        service = new GlobalImportanceService(

                transactionService,

                mlServiceClient
        );
    }

    private ModelIdentity identity() {

        return new ModelIdentity(

                "random_forest",

                "1.0.0",

                "a".repeat(64),

                "b".repeat(64)
        );
    }

    private GlobalImportanceExecutionContext context(

            StoredGlobalImportanceResponse cached

    ) {

        return new GlobalImportanceExecutionContext(

                1L,

                1L,

                1L,

                "c".repeat(64),

                0.40,

                identity(),

                new PredictionRequest(List.of()),

                cached
        );
    }

    @Test
    void shouldReturnCachedImportanceWithoutCallingFastApi() {

        StoredGlobalImportanceResponse cached =
                mock(StoredGlobalImportanceResponse.class);

        when(transactionService.prepareGlobalImportance(1L))

                .thenReturn(context(cached));

        GlobalImportanceGenerationResponse response =
                service.generateGlobalImportance(1L);

        assertFalse(response.newly_generated());

        assertSame(
                cached,
                response.global_importance()
        );

        verify(transactionService)
                .prepareGlobalImportance(1L);

        verifyNoInteractions(mlServiceClient);

        verifyNoMoreInteractions(transactionService);
    }

    @Test
    void shouldGenerateAndPersistOnCacheMiss() {

        GlobalImportanceExecutionContext context =
                context(null);

        VerifiedGlobalImportance verified =
                mock(VerifiedGlobalImportance.class);

        StoredGlobalImportanceResponse stored =
                mock(StoredGlobalImportanceResponse.class);

        GlobalImportanceGenerationResponse expected =
                new GlobalImportanceGenerationResponse(

                        true,

                        "Global feature importance generated and stored",

                        stored
                );

        when(transactionService.prepareGlobalImportance(1L))

                .thenReturn(context);

        when(mlServiceClient.globalImportanceVerified(

                context.request(),

                context.modelIdentity()

        )).thenReturn(verified);

        when(transactionService.saveOrReuseGlobalImportance(

                context,

                verified

        )).thenReturn(expected);

        GlobalImportanceGenerationResponse actual =
                service.generateGlobalImportance(1L);

        assertSame(expected, actual);

        assertTrue(actual.newly_generated());

        verify(mlServiceClient, times(1))

                .globalImportanceVerified(

                        context.request(),

                        context.modelIdentity()
                );

        verify(transactionService, times(1))

                .saveOrReuseGlobalImportance(

                        context,

                        verified
                );
    }

    @Test
    void shouldReturnCacheCreatedByConcurrentRequest() {

        GlobalImportanceExecutionContext context =
                context(null);

        VerifiedGlobalImportance verified =
                mock(VerifiedGlobalImportance.class);

        StoredGlobalImportanceResponse cached =
                mock(StoredGlobalImportanceResponse.class);

        when(transactionService.prepareGlobalImportance(1L))

                .thenReturn(context);

        when(mlServiceClient.globalImportanceVerified(

                context.request(),

                context.modelIdentity()

        )).thenReturn(verified);

        when(transactionService.saveOrReuseGlobalImportance(

                context,

                verified

        )).thenReturn(

                new GlobalImportanceGenerationResponse(

                        false,

                        "Existing cached global importance returned",

                        cached
                )
        );

        GlobalImportanceGenerationResponse response =
                service.generateGlobalImportance(1L);

        assertFalse(response.newly_generated());

        assertSame(
                cached,
                response.global_importance()
        );
    }

    @Test
    void shouldNotPersistWhenFastApiFails() {

        GlobalImportanceExecutionContext context =
                context(null);

        when(transactionService.prepareGlobalImportance(1L))

                .thenReturn(context);

        when(mlServiceClient.globalImportanceVerified(

                context.request(),

                context.modelIdentity()

        )).thenThrow(

                new RestClientException(
                        "ML service unavailable"
                )
        );

        assertThrows(

                RestClientException.class,

                () -> service.generateGlobalImportance(1L)
        );

        verify(transactionService, never())

                .saveOrReuseGlobalImportance(
                        any(),
                        any()
                );
    }

    @Test
    void shouldNotCallFastApiForMissingAnalysis() {

        when(transactionService.prepareGlobalImportance(999L))

                .thenThrow(

                        new ResourceNotFoundException(
                                "Analysis not found"
                        )
                );

        assertThrows(

                ResourceNotFoundException.class,

                () -> service.generateGlobalImportance(999L)
        );

        verifyNoInteractions(mlServiceClient);
    }

    @Test
    void shouldNotCallFastApiForIncompleteAnalysis() {

        when(transactionService.prepareGlobalImportance(1L))

                .thenThrow(

                        new ResourceConflictException(
                                "Analysis is not completed"
                        )
                );

        assertThrows(

                ResourceConflictException.class,

                () -> service.generateGlobalImportance(1L)
        );

        verifyNoInteractions(mlServiceClient);
    }

    @Test
    void shouldRetrieveCacheWithoutCallingFastApi() {

        StoredGlobalImportanceResponse cached =
                mock(StoredGlobalImportanceResponse.class);

        when(transactionService.getCachedGlobalImportance(1L))

                .thenReturn(cached);

        StoredGlobalImportanceResponse response =
                service.getCachedGlobalImportance(1L);

        assertSame(cached, response);

        verifyNoInteractions(mlServiceClient);
    }

    @Test
    void shouldRejectMissingCacheWithoutCallingFastApi() {

        when(transactionService.getCachedGlobalImportance(1L))

                .thenThrow(

                        new ResourceNotFoundException(
                                "Cache not found"
                        )
                );

        assertThrows(

                ResourceNotFoundException.class,

                () -> service.getCachedGlobalImportance(1L)
        );

        verifyNoInteractions(mlServiceClient);
    }
}