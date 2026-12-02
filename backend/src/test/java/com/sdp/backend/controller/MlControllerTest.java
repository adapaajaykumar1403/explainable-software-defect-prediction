
package com.sdp.backend.controller;

import com.sdp.backend.client.MlServiceClient;
import com.sdp.backend.dto.ml.*;
import com.sdp.backend.exception.GlobalExceptionHandler;
import com.sdp.backend.service.PredictionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MlControllerTest {

    private MockMvc mockMvc;

    private MlServiceClient mlServiceClient;

    private PredictionService predictionService;

    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {

        mlServiceClient = mock(MlServiceClient.class);

        predictionService = mock(PredictionService.class);

        MlController controller = new MlController(
                mlServiceClient,
                predictionService
        );

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(
                        new GlobalExceptionHandler()
                )
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
    }

    private static final String COMPONENT_JSON = """
        {
            "component": "com.example.TestClass",
            "metrics": {
                "wmc": 3,
                "dit": 1,
                "noc": 0,
                "cbo": 10,
                "rfc": 18,
                "lcom": 3,
                "ca": 1,
                "ce": 9,
                "npm": 1,
                "lcom3": 1.1,
                "loc": 106,
                "dam": 0,
                "moa": 0,
                "mfa": 0,
                "cam": 0.444444444,
                "ic": 0,
                "cbm": 0,
                "amc": 32.66666667,
                "max_cc": 1,
                "avg_cc": 0.6667
            }
        }
        """;

    private static final String PREDICTION_JSON =
            "{\"components\":[" + COMPONENT_JSON + "]}";

    private static final String EXPLANATION_JSON =
            "{\"component\":" + COMPONENT_JSON + "}";

    @Test
    void shouldReturnMlHealth() throws Exception {

        when(mlServiceClient.getHealth())
                .thenReturn(Map.of(
                        "status", "UP",
                        "model_loaded", true,
                        "explainer_loaded", true
                ));

        mockMvc.perform(
                        get("/api/ml/health")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.model_loaded").value(true))
                .andExpect(jsonPath("$.explainer_loaded").value(true));

        verify(mlServiceClient).getHealth();
    }

    @Test
    void shouldReturnModelInformation() throws Exception {

        when(mlServiceClient.getModelInfo())
                .thenReturn(Map.of(
                        "model_name", "Random Forest",
                        "training_dataset", "ant-1.7",
                        "number_of_features", 20,
                        "classification_threshold", 0.4
                ));

        mockMvc.perform(
                        get("/api/ml/model-info")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model_name")
                        .value("Random Forest"))
                .andExpect(jsonPath("$.training_dataset")
                        .value("ant-1.7"))
                .andExpect(jsonPath("$.number_of_features")
                        .value(20))
                .andExpect(jsonPath("$.classification_threshold")
                        .value(0.4));

        verify(mlServiceClient).getModelInfo();
    }

    @Test
    void shouldReturnPrediction() throws Exception {

        PredictionResult prediction =
                new PredictionResult(
                        "com.example.TestClass",
                        0.75,
                        1,
                        "Defective"
                );

        PredictionResponse response =
                new PredictionResponse(
                        "Random Forest",
                        0.4,
                        1,
                        1,
                        0,
                        List.of(prediction)
                );

        when(predictionService.predict(
                any(PredictionRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                        post("/api/ml/predict")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(PREDICTION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model_name")
                        .value("Random Forest"))
                .andExpect(jsonPath("$.total_components").value(1))
                .andExpect(jsonPath("$.predicted_defective").value(1))
                .andExpect(jsonPath("$.predictions.length()").value(1))
                .andExpect(jsonPath("$.predictions[0].component")
                        .value("com.example.TestClass"))
                .andExpect(jsonPath("$.predictions[0].defect_probability")
                        .value(0.75))
                .andExpect(jsonPath("$.predictions[0].predicted_defect")
                        .value(1));

        verify(predictionService)
                .predict(any(PredictionRequest.class));
    }

    @Test
    void shouldReturnPrioritization() throws Exception {

        PrioritizationResult ranking =
                new PrioritizationResult(
                        "com.example.TestClass",
                        0.75,
                        1,
                        "Defective",
                        1
                );

        PrioritizationResponse response =
                new PrioritizationResponse(
                        "Random Forest",
                        0.4,
                        1,
                        1,
                        0,
                        List.of(ranking)
                );

        when(predictionService.prioritize(
                any(PredictionRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                        post("/api/ml/prioritize")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(PREDICTION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_components").value(1))
                .andExpect(jsonPath("$.rankings.length()").value(1))
                .andExpect(jsonPath("$.rankings[0].risk_rank").value(1))
                .andExpect(jsonPath("$.rankings[0].defect_probability")
                        .value(0.75))
                .andExpect(jsonPath("$.predictions").doesNotExist());

        verify(predictionService)
                .prioritize(any(PredictionRequest.class));
    }

    @Test
    void shouldReturnIndividualExplanation() throws Exception {

        FeatureContribution contribution =
                new FeatureContribution(
                        "loc",
                        106.0,
                        0.5,
                        0.5,
                        "Increases defect score"
                );

        ExplanationResponse response =
                new ExplanationResponse(
                        "com.example.TestClass",
                        0.75,
                        1,
                        "Defective",
                        "Random Forest",
                        0.4,
                        0.25,
                        0.75,
                        true,
                        List.of(contribution)
                );

        when(predictionService.explain(
                any(ExplanationRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                        post("/api/ml/explain")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(EXPLANATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.component")
                        .value("com.example.TestClass"))
                .andExpect(jsonPath("$.explanation_valid").value(true))
                .andExpect(jsonPath("$.base_value").value(0.25))
                .andExpect(jsonPath("$.reconstructed_probability")
                        .value(0.75))
                .andExpect(jsonPath("$.feature_contributions[0].feature")
                        .value("loc"))
                .andExpect(jsonPath("$.feature_contributions[0].shap_value")
                        .value(0.5));

        verify(predictionService)
                .explain(any(ExplanationRequest.class));
    }

    @Test
    void shouldReturnGlobalImportance() throws Exception {

        GlobalFeatureImportance importance =
                new GlobalFeatureImportance(
                        1,
                        "loc",
                        0.05
                );

        GlobalImportanceResponse response =
                new GlobalImportanceResponse(
                        "Random Forest",
                        "ant-1.7",
                        1,
                        1,
                        "Mean Absolute SHAP",
                        List.of(importance)
                );

        when(predictionService.globalImportance(
                any(PredictionRequest.class)
        )).thenReturn(response);

        mockMvc.perform(
                        post("/api/ml/global-importance")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(PREDICTION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model_name")
                        .value("Random Forest"))
                .andExpect(jsonPath("$.importance_method")
                        .value("Mean Absolute SHAP"))
                .andExpect(jsonPath("$.feature_importance[0].rank")
                        .value(1))
                .andExpect(jsonPath("$.feature_importance[0].feature")
                        .value("loc"))
                .andExpect(jsonPath(
                        "$.feature_importance[0].mean_absolute_shap"
                ).value(0.05));

        verify(predictionService)
                .globalImportance(any(PredictionRequest.class));
    }

    @Test
    void shouldRejectEmptyComponentList() throws Exception {

        mockMvc.perform(
                        post("/api/ml/predict")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"components\":[]}")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message")
                        .value("Request validation failed"))
                .andExpect(jsonPath("$.field_errors.components")
                        .exists());

        verifyNoInteractions(predictionService);
    }

    @Test
    void shouldRejectMissingNestedMetrics() throws Exception {

        String invalidJson = """
            {
                "component": {
                    "component": "TestClass",
                    "metrics": {
                        "loc": 500
                    }
                }
            }
            """;

        mockMvc.perform(
                        post("/api/ml/explain")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("VALIDATION_FAILED"))
                .andExpect(jsonPath(
                        "$.field_errors['component.metrics.wmc']"
                ).exists())
                .andExpect(jsonPath(
                        "$.field_errors['component.metrics.rfc']"
                ).exists())
                .andExpect(jsonPath(
                        "$.field_errors['component.metrics.loc']"
                ).doesNotExist());

        verifyNoInteractions(predictionService);
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        mockMvc.perform(
                        post("/api/ml/predict")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"components\":")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("INVALID_JSON"))
                .andExpect(jsonPath("$.message").isNotEmpty());

        verifyNoInteractions(predictionService);
    }

    @Test
    void shouldHandleMlServiceUnavailable() throws Exception {

        when(mlServiceClient.getHealth())
                .thenThrow(
                        new ResourceAccessException(
                                "Connection refused"
                        )
                );

        mockMvc.perform(
                        get("/api/ml/health")
                )
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error")
                        .value("ML_SERVICE_UNAVAILABLE"))
                .andExpect(jsonPath("$.message")
                        .value(
                                "Unable to communicate with "
                                        + "the machine learning service"
                        ));
    }

    @Test
    void shouldHandleMlServiceTimeout() throws Exception {

        when(predictionService.predict(
                any(PredictionRequest.class)
        )).thenThrow(
                new ResourceAccessException(
                        "Read timed out",
                        new SocketTimeoutException("Read timed out")
                )
        );

        mockMvc.perform(
                        post("/api/ml/predict")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(PREDICTION_JSON)
                )
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.error")
                        .value("ML_SERVICE_TIMEOUT"))
                .andExpect(jsonPath("$.status").value(504))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldHandleUnexpectedMlFailure() throws Exception {

        when(predictionService.predict(
                any(PredictionRequest.class)
        )).thenThrow(
                org.springframework.web.client.HttpServerErrorException
                        .create(
                                org.springframework.http.HttpStatus
                                        .INTERNAL_SERVER_ERROR,
                                "Internal Server Error",
                                org.springframework.http.HttpHeaders.EMPTY,
                                new byte[0],
                                java.nio.charset.StandardCharsets.UTF_8
                        )
        );

        mockMvc.perform(
                        post("/api/ml/predict")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(PREDICTION_JSON)
                )
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error")
                        .value("ML_SERVICE_ERROR"))
                .andExpect(jsonPath("$.status").value(502));
    }
}