
package com.sdp.backend.controller;

import com.sdp.backend.dto.ml.*;
import com.sdp.backend.exception.GlobalExceptionHandler;
import com.sdp.backend.service.CsvProcessingService;
import com.sdp.backend.service.PredictionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.ArgumentCaptor;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DatasetControllerTest {

    private MockMvc mockMvc;

    private PredictionService predictionService;

    private static final String FEATURES =
            "wmc,dit,noc,cbo,rfc,lcom,ca,ce,npm,"
                    + "lcom3,loc,dam,moa,mfa,cam,ic,"
                    + "cbm,amc,max_cc,avg_cc";

    private static final String METRICS =
            "3,1,0,10,18,3,1,9,1,"
                    + "1.1,106,0,0,0,0.444444444,"
                    + "0,0,32.66666667,1,0.6667";

    @BeforeEach
    void setUp() {

        CsvProcessingService csvProcessingService =
                new CsvProcessingService(1000);

        predictionService =
                mock(PredictionService.class);

        DatasetController controller =
                new DatasetController(
                        csvProcessingService,
                        predictionService
                );

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(
                        new GlobalExceptionHandler()
                )
                .build();
    }

    private MockMultipartFile createCsv(String content) {

        return new MockMultipartFile(
                "file",
                "test.csv",
                "text/csv",
                content.getBytes(StandardCharsets.UTF_8)
        );
    }

    private MockMultipartFile validCsv() {

        return createCsv(
                "component," + FEATURES + ",bug\n"
                        + "com.example.TestClass,"
                        + METRICS + ",2\n"
        );
    }

    @Test
    void shouldPreviewLabeledDataset() throws Exception {

        mockMvc.perform(
                        multipart("/api/datasets/preview")
                                .file(validCsv())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.file_name").value("test.csv"))
                .andExpect(jsonPath("$.total_components").value(1))
                .andExpect(jsonPath("$.number_of_features").value(20))
                .andExpect(jsonPath("$.actual_labels_available")
                        .value(true))
                .andExpect(jsonPath("$.actual_defective").value(1))
                .andExpect(jsonPath("$.actual_non_defective").value(0))
                .andExpect(jsonPath("$.sample_components[0].component")
                        .value("com.example.TestClass"))
                .andExpect(jsonPath("$.sample_components[0].metrics.loc")
                        .value(106.0));

        verifyNoInteractions(predictionService);
    }

    @Test
    void shouldPreviewUnlabeledDataset() throws Exception {

        MockMultipartFile file = createCsv(
                "component," + FEATURES + "\n"
                        + "com.example.TestClass," + METRICS + "\n"
        );

        mockMvc.perform(
                        multipart("/api/datasets/preview")
                                .file(file)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_components").value(1))
                .andExpect(jsonPath("$.actual_labels_available")
                        .value(false))
                .andExpect(jsonPath("$.actual_defective")
                        .value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.actual_non_defective")
                        .value(org.hamcrest.Matchers.nullValue()));

        verifyNoInteractions(predictionService);
    }

    @Test
    void shouldAcceptOriginalPromiseFormat() throws Exception {

        MockMultipartFile file = createCsv(
                "name,version,name," + FEATURES + ",bug\n"
                        + "ant,1.7,com.example.TestClass,"
                        + METRICS + ",2\n"
        );

        mockMvc.perform(
                        multipart("/api/datasets/preview")
                                .file(file)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_components").value(1))
                .andExpect(jsonPath("$.sample_components[0].component")
                        .value("com.example.TestClass"));
    }

    @Test
    void shouldPredictUploadedDataset() throws Exception {

        PredictionResponse response =
                new PredictionResponse(
                        "Random Forest",
                        0.4,
                        1,
                        1,
                        0,
                        List.of(
                                new PredictionResult(
                                        "com.example.TestClass",
                                        0.8,
                                        1,
                                        "Defective"
                                )
                        )
                );

        when(predictionService.predict(
                any(PredictionRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                        multipart("/api/datasets/predict")
                                .file(validCsv())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_components").value(1))
                .andExpect(jsonPath("$.predicted_defective").value(1))
                .andExpect(jsonPath("$.predictions[0].defect_probability")
                        .value(0.8));

        ArgumentCaptor<PredictionRequest> captor =
                ArgumentCaptor.forClass(PredictionRequest.class);

        verify(predictionService).predict(captor.capture());

        PredictionRequest actualRequest = captor.getValue();

        assertEquals(1, actualRequest.components().size());

        ComponentInput component =
                actualRequest.components().get(0);

        assertEquals(
                "com.example.TestClass",
                component.component()
        );

        assertEquals(
                106.0,
                component.metrics().loc(),
                1e-9
        );

        assertEquals(
                3.0,
                component.metrics().wmc(),
                1e-9
        );
    }

    @Test
    void shouldPrioritizeUploadedDataset() throws Exception {

        PrioritizationResponse response =
                new PrioritizationResponse(
                        "Random Forest",
                        0.4,
                        1,
                        1,
                        0,
                        List.of(
                                new PrioritizationResult(
                                        "com.example.TestClass",
                                        0.8,
                                        1,
                                        "Defective",
                                        1
                                )
                        )
                );

        when(predictionService.prioritize(
                any(PredictionRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                        multipart("/api/datasets/prioritize")
                                .file(validCsv())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rankings.length()").value(1))
                .andExpect(jsonPath("$.rankings[0].risk_rank").value(1))
                .andExpect(jsonPath("$.rankings[0].component")
                        .value("com.example.TestClass"))
                .andExpect(jsonPath("$.predictions").doesNotExist());

        verify(predictionService)
                .prioritize(any(PredictionRequest.class));
    }

    @Test
    void shouldReturnUploadedDatasetGlobalImportance()
            throws Exception {

        GlobalImportanceResponse response =
                new GlobalImportanceResponse(
                        "Random Forest",
                        "ant-1.7",
                        1,
                        1,
                        "Mean Absolute SHAP",
                        List.of(
                                new GlobalFeatureImportance(
                                        1,
                                        "loc",
                                        0.05
                                )
                        )
                );

        when(predictionService.globalImportance(
                any(PredictionRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                        multipart("/api/datasets/global-importance")
                                .file(validCsv())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_components").value(1))
                .andExpect(jsonPath("$.importance_method")
                        .value("Mean Absolute SHAP"))
                .andExpect(jsonPath("$.feature_importance[0].feature")
                        .value("loc"));

        verify(predictionService)
                .globalImportance(any(PredictionRequest.class));
    }

    @Test
    void shouldRejectDatasetWithMissingFeature()
            throws Exception {

        String csv =
                "component," + FEATURES + "\n"
                        + "TestClass," + METRICS + "\n";

        csv = csv.replace(",loc,", ",unknown_metric,");

        mockMvc.perform(
                        multipart("/api/datasets/preview")
                                .file(createCsv(csv))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("INVALID_DATASET"))
                .andExpect(jsonPath("$.message")
                        .value("Missing required software metrics: [loc]"));

        verifyNoInteractions(predictionService);
    }

    @Test
    void shouldRejectMissingUploadedFile() throws Exception {

        mockMvc.perform(
                        multipart("/api/datasets/preview")
                                .param("other", "value")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("MISSING_FILE"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "Required multipart field is missing: file"
                        ));

        verifyNoInteractions(predictionService);
    }

    @Test
    void shouldRejectEmptyUploadedFile() throws Exception {

        MockMultipartFile file = createCsv("");

        mockMvc.perform(
                        multipart("/api/datasets/preview")
                                .file(file)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("INVALID_DATASET"))
                .andExpect(jsonPath("$.message")
                        .value("Uploaded CSV file is empty"));

        verifyNoInteractions(predictionService);
    }

    @Test
    void shouldNotCallPredictionServiceForInvalidDataset()
            throws Exception {

        String csv =
                "component," + FEATURES + "\n"
                        + "TestClass," + METRICS + "\n";

        csv = csv.replace(",106,", ",invalid_value,");

        mockMvc.perform(
                        multipart("/api/datasets/predict")
                                .file(createCsv(csv))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("INVALID_DATASET"))
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString(
                                "Invalid numerical value"
                        )));

        verifyNoInteractions(predictionService);
    }
}