package com.sdp.backend.controller;

import com.sdp.backend.dto.explanation.*;

import com.sdp.backend.exception.ResourceConflictException;
import com.sdp.backend.exception.ResourceNotFoundException;

import com.sdp.backend.service.GlobalImportanceService;
import com.sdp.backend.util.MetricSchema;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.client.RestClientException;

import org.springframework.http.MediaType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet
        .request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet
        .result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class GlobalImportanceControllerTest {

    private static final String BASE_URL =
            "/api/analyses";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private GlobalImportanceService globalImportanceService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders

                .webAppContextSetup(webApplicationContext)

                .build();
    }

    private StoredGlobalImportanceResponse storedResponse() {

        List<StoredGlobalFeatureImportance> items =
                new ArrayList<>();

        Instant createdAt =
                Instant.parse("2026-12-05T10:00:00Z");

        for (int i = 0;
             i < MetricSchema.FEATURE_COUNT;
             i++) {

            items.add(

                    new StoredGlobalFeatureImportance(

                            (long) i + 1,

                            i + 1,

                            MetricSchema.FEATURES.get(i),

                            (20 - i) / 1000.0,

                            createdAt
                    )
            );
        }

        return new StoredGlobalImportanceResponse(

                1L,

                1L,

                1L,

                "Random Forest",

                "1.0.0",

                "ant-1.7",

                0.40,

                745,

                20,

                "Mean Absolute SHAP",

                "PROBABILITY",

                "TreeExplainer",

                "0.54.1",

                "shap-probability-v1",

                List.copyOf(items)
        );
    }

    @Test
    void shouldReturn201WhenGlobalImportanceIsGenerated()
            throws Exception {

        when(globalImportanceService
                .generateGlobalImportance(1L))

                .thenReturn(

                        new GlobalImportanceGenerationResponse(

                                true,

                                "Global feature importance generated and stored",

                                storedResponse()
                        )
                );

        mockMvc.perform(

                        post(
                                BASE_URL
                                        + "/1/global-importance"
                        )
                                .accept(MediaType.APPLICATION_JSON)
                )

                .andExpect(status().isCreated())

                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                )

                .andExpect(
                        jsonPath("$.newly_generated")
                                .value(true)
                )

                .andExpect(
                        jsonPath("$.global_importance.analysis_id")
                                .value(1)
                )

                .andExpect(
                        jsonPath("$.global_importance.total_components")
                                .value(745)
                )

                .andExpect(
                        jsonPath("$.global_importance.number_of_features")
                                .value(20)
                )

                .andExpect(
                        jsonPath(
                                "$.global_importance.feature_importance.length()"
                        ).value(20)
                );

        verify(globalImportanceService)
                .generateGlobalImportance(1L);

        verifyNoMoreInteractions(globalImportanceService);
    }

    @Test
    void shouldReturn200WhenExistingCacheIsReused()
            throws Exception {

        when(globalImportanceService
                .generateGlobalImportance(1L))

                .thenReturn(

                        new GlobalImportanceGenerationResponse(

                                false,

                                "Existing cached global importance returned",

                                storedResponse()
                        )
                );

        mockMvc.perform(

                        post(
                                BASE_URL
                                        + "/1/global-importance"
                        )
                )

                .andExpect(status().isOk())

                .andExpect(
                        jsonPath("$.newly_generated")
                                .value(false)
                )

                .andExpect(
                        jsonPath("$.message").value(
                                "Existing cached global importance returned"
                        )
                )

                .andExpect(
                        jsonPath(
                                "$.global_importance.feature_importance.length()"
                        ).value(20)
                );

        verify(globalImportanceService)
                .generateGlobalImportance(1L);

        verifyNoMoreInteractions(globalImportanceService);
    }

    @Test
    void shouldRetrieveStoredGlobalImportance()
            throws Exception {

        when(globalImportanceService
                .getCachedGlobalImportance(1L))

                .thenReturn(storedResponse());

        mockMvc.perform(

                        get(
                                BASE_URL
                                        + "/1/global-importance"
                        )
                )

                .andExpect(status().isOk())

                .andExpect(
                        jsonPath("$.analysis_id")
                                .value(1)
                )

                .andExpect(
                        jsonPath("$.dataset_id")
                                .value(1)
                )

                .andExpect(
                        jsonPath("$.model_id")
                                .value(1)
                )

                .andExpect(
                        jsonPath("$.model_name")
                                .value("Random Forest")
                )

                .andExpect(
                        jsonPath("$.model_version")
                                .value("1.0.0")
                )

                .andExpect(
                        jsonPath("$.classification_threshold")
                                .value(0.40)
                )

                .andExpect(
                        jsonPath("$.output_space")
                                .value("PROBABILITY")
                )

                .andExpect(
                        jsonPath("$.importance_method")
                                .value("Mean Absolute SHAP")
                )

                .andExpect(
                        jsonPath("$.feature_importance.length()")
                                .value(20)
                );

        verify(globalImportanceService)
                .getCachedGlobalImportance(1L);

        verifyNoMoreInteractions(globalImportanceService);
    }

    @Test
    void shouldSerializeImportanceRecordsCorrectly()
            throws Exception {

        when(globalImportanceService
                .getCachedGlobalImportance(1L))

                .thenReturn(storedResponse());

        mockMvc.perform(

                        get(
                                BASE_URL
                                        + "/1/global-importance"
                        )
                )

                .andExpect(status().isOk())

                .andExpect(
                        jsonPath(
                                "$.feature_importance[0].importance_id"
                        ).value(1)
                )

                .andExpect(
                        jsonPath(
                                "$.feature_importance[0].rank"
                        ).value(1)
                )

                .andExpect(
                        jsonPath(
                                "$.feature_importance[0].feature"
                        ).value("wmc")
                )

                .andExpect(
                        jsonPath(
                                "$.feature_importance[0].mean_absolute_shap"
                        ).value(0.020)
                )

                .andExpect(
                        jsonPath(
                                "$.feature_importance[0].created_at"
                        ).exists()
                )

                .andExpect(
                        jsonPath(
                                "$.feature_importance[19].rank"
                        ).value(20)
                )

                .andExpect(
                        jsonPath(
                                "$.feature_importance[19].feature"
                        ).value("avg_cc")
                );

        verify(globalImportanceService)
                .getCachedGlobalImportance(1L);
    }

    @Test
    void shouldReturn404ForMissingCache()
            throws Exception {

        when(globalImportanceService
                .getCachedGlobalImportance(1L))

                .thenThrow(

                        new ResourceNotFoundException(
                                "Cached global importance not found"
                        )
                );

        mockMvc.perform(

                        get(
                                BASE_URL
                                        + "/1/global-importance"
                        )
                )

                .andExpect(status().isNotFound());

        verify(globalImportanceService)
                .getCachedGlobalImportance(1L);
    }

    @Test
    void shouldReturn404ForMissingAnalysis()
            throws Exception {

        when(globalImportanceService
                .generateGlobalImportance(999L))

                .thenThrow(

                        new ResourceNotFoundException(
                                "Analysis not found"
                        )
                );

        mockMvc.perform(

                        post(
                                BASE_URL
                                        + "/999/global-importance"
                        )
                )

                .andExpect(status().isNotFound());

        verify(globalImportanceService)
                .generateGlobalImportance(999L);
    }

    @Test
    void shouldReturn409ForIncompleteAnalysis()
            throws Exception {

        when(globalImportanceService
                .generateGlobalImportance(1L))

                .thenThrow(

                        new ResourceConflictException(
                                "Global importance requires a completed analysis"
                        )
                );

        mockMvc.perform(

                        post(
                                BASE_URL
                                        + "/1/global-importance"
                        )
                )

                .andExpect(status().isConflict());

        verify(globalImportanceService)
                .generateGlobalImportance(1L);
    }

    @Test
    void shouldReturnUpstreamErrorWhenMlServiceFails()
            throws Exception {

        when(globalImportanceService
                .generateGlobalImportance(1L))

                .thenThrow(

                        new RestClientException(
                                "Invalid ML global importance"
                        )
                );

        mockMvc.perform(

                        post(
                                BASE_URL
                                        + "/1/global-importance"
                        )
                )

                .andExpect(status().is5xxServerError());

        verify(globalImportanceService)
                .generateGlobalImportance(1L);
    }

    @Test
    void shouldRejectInvalidAnalysisId()
            throws Exception {

        mockMvc.perform(

                        get(
                                BASE_URL
                                        + "/invalid/global-importance"
                        )
                )

                .andExpect(status().isBadRequest());

        verifyNoInteractions(globalImportanceService);
    }

    @Test
    void shouldRejectUnsupportedHttpMethod()
            throws Exception {

        mockMvc.perform(

                        put(
                                BASE_URL
                                        + "/1/global-importance"
                        )
                )

                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(globalImportanceService);
    }
}