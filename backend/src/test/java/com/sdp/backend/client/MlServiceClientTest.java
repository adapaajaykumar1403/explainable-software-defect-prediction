
package com.sdp.backend.client;

import com.sdp.backend.dto.ml.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import org.springframework.test.web.client.MockRestServiceServer;
import com.sdp.backend.dto.explanation.VerifiedGlobalImportance;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;

import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import com.sdp.backend.dto.analysis.ModelIdentity;
import com.sdp.backend.dto.analysis.VerifiedPrioritizationResponse;





class MlServiceClientTest {

    private static final String BASE_URL =
            "http://127.0.0.1:8000";

    private MockRestServiceServer mockServer;

    private MlServiceClient mlServiceClient;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder =
                RestClient.builder()
                        .baseUrl(BASE_URL);

        mockServer = MockRestServiceServer
                .bindTo(builder)
                .build();

        mlServiceClient =
                new MlServiceClient(builder.build());
    }

    @AfterEach
    void tearDown() {

        mockServer.verify();
    }

    private ComponentInput createComponent() {

        SoftwareMetrics metrics =
                new SoftwareMetrics(
                        3.0, 1.0, 0.0, 10.0, 18.0,
                        3.0, 1.0, 9.0, 1.0, 1.1,
                        106.0, 0.0, 0.0, 0.0,
                        0.444444444,
                        0.0, 0.0, 32.66666667,
                        1.0, 0.6667
                );

        return new ComponentInput(
                "com.example.TestClass",
                metrics
        );
    }

    private PredictionRequest createRequest() {

        return new PredictionRequest(
                List.of(createComponent())
        );
    }

    @Test
    void shouldFetchMlHealth() {

        String responseJson = """
            {
                "status": "UP",
                "service": "Software Defect Prediction ML Service",
                "model_loaded": true,
                "explainer_loaded": true
            }
            """;

        mockServer.expect(
                        requestTo(BASE_URL + "/health")
                )
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        Map<String, Object> response =
                mlServiceClient.getHealth();

        assertNotNull(response);

        assertEquals("UP", response.get("status"));

        assertEquals(true, response.get("model_loaded"));

        assertEquals(true, response.get("explainer_loaded"));
    }

    @Test
    void shouldFetchModelInformation() {

        String responseJson = """
            {
                "model_name": "Random Forest",
                "training_dataset": "ant-1.7",
                "number_of_features": 20,
                "classification_threshold": 0.4,
                "class_labels": {
                    "0": "Non-defective",
                    "1": "Defective"
                }
            }
            """;

        mockServer.expect(
                        requestTo(BASE_URL + "/model-info")
                )
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        Map<String, Object> response =
                mlServiceClient.getModelInfo();

        assertNotNull(response);

        assertEquals(
                "Random Forest",
                response.get("model_name")
        );

        assertEquals(
                "ant-1.7",
                response.get("training_dataset")
        );

        assertEquals(
                20,
                ((Number) response.get(
                        "number_of_features"
                )).intValue()
        );

        assertEquals(
                0.4,
                ((Number) response.get(
                        "classification_threshold"
                )).doubleValue(),
                1e-9
        );
    }

    @Test
    void shouldSendPredictionRequestAndDeserializeResponse() {

        String responseJson = """
            {
                "model_name": "Random Forest",
                "classification_threshold": 0.4,
                "total_components": 1,
                "predicted_defective": 1,
                "predicted_non_defective": 0,
                "predictions": [
                    {
                        "component": "com.example.TestClass",
                        "defect_probability": 0.75,
                        "predicted_defect": 1,
                        "prediction_label": "Defective"
                    }
                ]
            }
            """;

        mockServer.expect(
                        requestTo(BASE_URL + "/predict")
                )
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.components.length()")
                        .value(1))
                .andExpect(jsonPath("$.components[0].component")
                        .value("com.example.TestClass"))
                .andExpect(jsonPath("$.components[0].metrics.loc")
                        .value(106.0))
                .andExpect(jsonPath("$.components[0].metrics.wmc")
                        .value(3.0))
                .andExpect(jsonPath("$.components[0].bug")
                        .doesNotExist())
                .andExpect(jsonPath("$.components[0].metrics.bug")
                        .doesNotExist())
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        PredictionResponse response =
                mlServiceClient.predict(createRequest());

        assertNotNull(response);

        assertEquals("Random Forest", response.model_name());

        assertEquals(0.4,
                response.classification_threshold(), 1e-9);

        assertEquals(1, response.total_components());

        assertEquals(1, response.predicted_defective());

        assertEquals(0, response.predicted_non_defective());

        assertEquals(1, response.predictions().size());

        PredictionResult prediction =
                response.predictions().get(0);

        assertEquals(
                "com.example.TestClass",
                prediction.component()
        );

        assertEquals(
                0.75,
                prediction.defect_probability(),
                1e-9
        );

        assertEquals(1, prediction.predicted_defect());

        assertEquals(
                "Defective",
                prediction.prediction_label()
        );
    }

    @Test
    void shouldFetchPrioritizedComponents() {

        String responseJson = """
            {
                "model_name": "Random Forest",
                "classification_threshold": 0.4,
                "total_components": 1,
                "predicted_defective": 1,
                "predicted_non_defective": 0,
                "rankings": [
                    {
                        "risk_rank": 1,
                        "component": "com.example.TestClass",
                        "defect_probability": 0.75,
                        "predicted_defect": 1,
                        "prediction_label": "Defective"
                    }
                ]
            }
            """;

        mockServer.expect(
                        requestTo(BASE_URL + "/prioritize")
                )
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.components.length()")
                        .value(1))
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        PrioritizationResponse response =
                mlServiceClient.prioritize(createRequest());

        assertNotNull(response);

        assertEquals(1, response.total_components());

        assertEquals(1, response.rankings().size());

        PrioritizationResult ranking =
                response.rankings().get(0);

        assertEquals(1, ranking.risk_rank());

        assertEquals(
                "com.example.TestClass",
                ranking.component()
        );

        assertEquals(
                0.75,
                ranking.defect_probability(),
                1e-9
        );

        assertEquals(1, ranking.predicted_defect());
    }

    @Test
    void shouldDeserializeSignedShapContributions() {

        String responseJson = """
            {
                "component": "com.example.TestClass",
                "defect_probability": 0.45,
                "predicted_defect": 1,
                "prediction_label": "Defective",
                "model_name": "Random Forest",
                "classification_threshold": 0.4,
                "base_value": 0.25,
                "reconstructed_probability": 0.45,
                "explanation_valid": true,
                "feature_contributions": [
                    {
                        "feature": "loc",
                        "feature_value": 106.0,
                        "shap_value": 0.30,
                        "absolute_shap": 0.30,
                        "impact": "Increases defect score"
                    },
                    {
                        "feature": "rfc",
                        "feature_value": 18.0,
                        "shap_value": -0.10,
                        "absolute_shap": 0.10,
                        "impact": "Decreases defect score"
                    }
                ]
            }
            """;

        mockServer.expect(
                        requestTo(BASE_URL + "/explain")
                )
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.component.component")
                        .value("com.example.TestClass"))
                .andExpect(jsonPath("$.component.metrics.loc")
                        .value(106.0))
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        ExplanationRequest request =
                new ExplanationRequest(createComponent());

        ExplanationResponse response =
                mlServiceClient.explain(request);

        assertNotNull(response);

        assertTrue(response.explanation_valid());

        assertEquals(0.25, response.base_value(), 1e-9);

        assertEquals(
                0.45,
                response.reconstructed_probability(),
                1e-9
        );

        assertEquals(
                2,
                response.feature_contributions().size()
        );

        FeatureContribution positive =
                response.feature_contributions().get(0);

        FeatureContribution negative =
                response.feature_contributions().get(1);

        assertEquals("loc", positive.feature());

        assertEquals(
                0.30,
                positive.shap_value(),
                1e-9
        );

        assertEquals("rfc", negative.feature());

        assertEquals(
                -0.10,
                negative.shap_value(),
                1e-9
        );

        assertEquals(
                0.10,
                negative.absolute_shap(),
                1e-9
        );

        double reconstructed =
                response.base_value()
                        + response.feature_contributions()
                        .stream()
                        .mapToDouble(
                                FeatureContribution::shap_value
                        )
                        .sum();

        assertEquals(
                response.defect_probability(),
                reconstructed,
                1e-9
        );
    }

    @Test
    void shouldFetchGlobalFeatureImportance() {

        String responseJson = """
            {
                "model_name": "Random Forest",
                "training_dataset": "ant-1.7",
                "total_components": 1,
                "number_of_features": 2,
                "importance_method": "Mean Absolute SHAP",
                "feature_importance": [
                    {
                        "rank": 1,
                        "feature": "loc",
                        "mean_absolute_shap": 0.05
                    },
                    {
                        "rank": 2,
                        "feature": "rfc",
                        "mean_absolute_shap": 0.03
                    }
                ]
            }
            """;

        mockServer.expect(
                        requestTo(BASE_URL + "/global-importance")
                )
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.components.length()")
                        .value(1))
                .andRespond(withSuccess(
                        responseJson,
                        MediaType.APPLICATION_JSON
                ));

        GlobalImportanceResponse response =
                mlServiceClient.globalImportance(
                        createRequest()
                );

        assertNotNull(response);

        assertEquals(
                "Mean Absolute SHAP",
                response.importance_method()
        );

        assertEquals(
                2,
                response.number_of_features()
        );

        assertEquals(
                2,
                response.feature_importance().size()
        );

        GlobalFeatureImportance first =
                response.feature_importance().get(0);

        assertEquals(1, first.rank());

        assertEquals("loc", first.feature());

        assertEquals(
                0.05,
                first.mean_absolute_shap(),
                1e-9
        );

        assertTrue(
                first.mean_absolute_shap()
                        >= response.feature_importance()
                        .get(1)
                        .mean_absolute_shap()
        );
    }

    @Test
    void shouldPropagateUpstreamValidationError() {

        String errorJson = """
            {
                "detail": [
                    {
                        "loc": ["body", "components"],
                        "msg": "Invalid metrics",
                        "type": "value_error"
                    }
                ]
            }
            """;

        mockServer.expect(
                        requestTo(BASE_URL + "/predict")
                )
                .andExpect(method(HttpMethod.POST))
                .andRespond(
                        withStatus(HttpStatus.valueOf(422))
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .body(errorJson)
                );

        RestClientResponseException exception =
                assertThrows(
                        RestClientResponseException.class,
                        () -> mlServiceClient.predict(
                                createRequest()
                        )
                );

        assertEquals(
                422,
                exception.getStatusCode().value()
        );

        assertTrue(
                exception.getResponseBodyAsString()
                        .contains("Invalid metrics")
        );
    }

    @Test
    void shouldPropagateUpstreamServerError() {

        mockServer.expect(
                        requestTo(BASE_URL + "/predict")
                )
                .andExpect(method(HttpMethod.POST))
                .andRespond(
                        withStatus(
                                HttpStatus.INTERNAL_SERVER_ERROR
                        )
                                .contentType(MediaType.APPLICATION_JSON)
                                .body("""
                            {
                                "detail": "Prediction failed"
                            }
                            """)
                );

        RestClientResponseException exception =
                assertThrows(
                        RestClientResponseException.class,
                        () -> mlServiceClient.predict(
                                createRequest()
                        )
                );

        assertEquals(
                500,
                exception.getStatusCode().value()
        );
    }

    @Test
    void shouldPropagateUpstreamUnavailableResponse() {

        mockServer.expect(
                        requestTo(BASE_URL + "/health")
                )
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withStatus(
                                HttpStatus.SERVICE_UNAVAILABLE
                        )
                                .contentType(MediaType.APPLICATION_JSON)
                                .body("""
                            {
                                "detail": "Model unavailable"
                            }
                            """)
                );

        RestClientResponseException exception =
                assertThrows(
                        RestClientResponseException.class,
                        () -> mlServiceClient.getHealth()
                );

        assertEquals(
                503,
                exception.getStatusCode().value()
        );
    }

    @Test
    void shouldRejectMalformedUpstreamJson() {

        mockServer.expect(
                        requestTo(BASE_URL + "/predict")
                )
                .andExpect(method(HttpMethod.POST))
                .andRespond(
                        withSuccess(
                                "{invalid-json",
                                MediaType.APPLICATION_JSON
                        )
                );

        assertThrows(
                RestClientException.class,
                () -> mlServiceClient.predict(
                        createRequest()
                )
        );
    }

    @Test
    void shouldHandleConnectionRefused() {

        mockServer.expect(
                        requestTo(BASE_URL + "/health")
                )
                .andExpect(method(HttpMethod.GET))
                .andRespond(request -> {
                    throw new ConnectException(
                            "Connection refused"
                    );
                });

        ResourceAccessException exception =
                assertThrows(
                        ResourceAccessException.class,
                        () -> mlServiceClient.getHealth()
                );

        assertInstanceOf(
                ConnectException.class,
                exception.getCause()
        );
    }

    @Test
    void shouldHandleReadTimeout() {

        mockServer.expect(
                        requestTo(BASE_URL + "/predict")
                )
                .andExpect(method(HttpMethod.POST))
                .andRespond(request -> {
                    throw new SocketTimeoutException(
                            "Read timed out"
                    );
                });

        ResourceAccessException exception =
                assertThrows(
                        ResourceAccessException.class,
                        () -> mlServiceClient.predict(
                                createRequest()
                        )
                );

        assertInstanceOf(
                SocketTimeoutException.class,
                exception.getCause()
        );
    }


    private ModelIdentity testIdentity() {

        return new ModelIdentity(

                "random_forest",

                "test-1.0.0",

                "a".repeat(64),

                "b".repeat(64)
        );
    }


    private PredictionRequest verifiedRequest() {

        SoftwareMetrics metrics =
                new SoftwareMetrics(

                        3.0, 1.0, 0.0, 10.0, 18.0,

                        3.0, 1.0, 9.0, 1.0, 1.1,

                        106.0, 0.0, 0.0, 0.0, 0.44,

                        0.0, 0.0, 32.6, 1.0, 0.66
                );

        return new PredictionRequest(

                List.of(

                        new ComponentInput(
                                "com.example.ClassA",
                                metrics
                        )
                )
        );
    }


    private String verifiedResponseJson() {

        return """
            {
                "model_name": "Random Forest",
                "classification_threshold": 0.4,
                "total_components": 1,
                "predicted_defective": 0,
                "predicted_non_defective": 1,
                "rankings": [
                    {
                        "component": "com.example.ClassA",
                        "defect_probability": 0.2,
                        "predicted_defect": 0,
                        "prediction_label": "Non-defective",
                        "risk_rank": 1
                    }
                ]
            }
            """;
    }


    private HttpHeaders identityHeaders() {

        ModelIdentity identity = testIdentity();

        HttpHeaders headers = new HttpHeaders();

        headers.set(
                "X-Model-Key",
                identity.modelKey()
        );

        headers.set(
                "X-Model-Version",
                identity.modelVersion()
        );

        headers.set(
                "X-Artifact-SHA256",
                identity.artifactSha256()
        );

        headers.set(
                "X-Config-SHA256",
                identity.configSha256()
        );

        return headers;
    }

    @Test
    void shouldSendAndVerifyModelIdentityHeaders() {

        ModelIdentity identity = testIdentity();

        mockServer.expect(
                        requestTo(
                                "http://127.0.0.1:8000/prioritize"
                        )
                )

                .andExpect(method(HttpMethod.POST))

                .andExpect(header(
                        "X-Model-Key",
                        identity.modelKey()
                ))

                .andExpect(header(
                        "X-Model-Version",
                        identity.modelVersion()
                ))

                .andExpect(header(
                        "X-Artifact-SHA256",
                        identity.artifactSha256()
                ))

                .andExpect(header(
                        "X-Config-SHA256",
                        identity.configSha256()
                ))

                .andRespond(
                        withSuccess(
                                verifiedResponseJson(),
                                MediaType.APPLICATION_JSON
                        ).headers(identityHeaders())
                );

        VerifiedPrioritizationResponse response =
                mlServiceClient.prioritizeVerified(

                        verifiedRequest(),

                        identity
                );

        assertEquals(
                1,
                response.total_components()
        );

        assertEquals(
                0.20,
                response.rankings()
                        .get(0)
                        .defect_probability(),
                1e-12
        );

        mockServer.verify();
    }


    @Test
    void shouldRejectMissingResponseIdentityHeaders() {

        mockServer.expect(
                        requestTo(
                                "http://127.0.0.1:8000/prioritize"
                        )
                )

                .andRespond(
                        withSuccess(
                                verifiedResponseJson(),
                                MediaType.APPLICATION_JSON
                        )
                );

        assertThrows(
                RestClientException.class,

                () -> mlServiceClient.prioritizeVerified(

                        verifiedRequest(),

                        testIdentity()
                )
        );

        mockServer.verify();
    }


    @Test
    void shouldRejectChangedArtifactIdentityInResponse() {

        HttpHeaders headers = identityHeaders();

        headers.set(
                "X-Artifact-SHA256",
                "c".repeat(64)
        );

        mockServer.expect(
                        requestTo(
                                "http://127.0.0.1:8000/prioritize"
                        )
                )

                .andRespond(
                        withSuccess(
                                verifiedResponseJson(),
                                MediaType.APPLICATION_JSON
                        ).headers(headers)
                );

        assertThrows(
                RestClientException.class,

                () -> mlServiceClient.prioritizeVerified(

                        verifiedRequest(),

                        testIdentity()
                )
        );

        mockServer.verify();
    }


    @Test
    void shouldRejectUpstreamModelIdentityConflict() {

        mockServer.expect(
                        requestTo(
                                "http://127.0.0.1:8000/prioritize"
                        )
                )

                .andRespond(
                        withStatus(HttpStatus.CONFLICT)

                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )

                                .body("""
                          {
                              "detail":
                                  "Model identity mismatch"
                          }
                          """)
                );

        RestClientException exception =
                assertThrows(
                        RestClientException.class,

                        () -> mlServiceClient.prioritizeVerified(

                                verifiedRequest(),

                                testIdentity()
                        )
                );

        assertTrue(
                exception.getMessage()
                        .contains("identity mismatch")
        );

        mockServer.verify();
    }

    private String globalImportanceJson() {

        return """
            {
                "model_name": "Random Forest",
                "training_dataset": "ant-1.7",
                "total_components": 1,
                "number_of_features": 20,
                "importance_method": "Mean Absolute SHAP",
                "feature_importance": [
                    {
                        "rank": 1,
                        "feature": "loc",
                        "mean_absolute_shap": 0.05
                    }
                ]
            }
            """;
    }

    private HttpHeaders globalImportanceHeaders() {

        HttpHeaders headers = identityHeaders();

        headers.set(
                "X-Explainer-Method",
                "TreeExplainer"
        );

        headers.set(
                "X-Explainer-Version",
                "0.54.1"
        );

        headers.set(
                "X-Explanation-Output-Space",
                "PROBABILITY"
        );

        headers.set(
                "X-Explanation-Schema-Version",
                "shap-probability-v1"
        );

        return headers;
    }
    @Test
    void shouldFetchVerifiedGlobalImportance() {

        ModelIdentity identity = testIdentity();

        mockServer.expect(
                        requestTo(
                                BASE_URL + "/global-importance"
                        )
                )

                .andExpect(method(HttpMethod.POST))

                .andExpect(header(
                        "X-Model-Key",
                        identity.modelKey()
                ))

                .andExpect(header(
                        "X-Model-Version",
                        identity.modelVersion()
                ))

                .andExpect(header(
                        "X-Artifact-SHA256",
                        identity.artifactSha256()
                ))

                .andExpect(header(
                        "X-Config-SHA256",
                        identity.configSha256()
                ))

                .andExpect(
                        jsonPath("$.components.length()")
                                .value(1)
                )

                .andRespond(

                        withSuccess(

                                globalImportanceJson(),

                                MediaType.APPLICATION_JSON

                        ).headers(globalImportanceHeaders())
                );

        VerifiedGlobalImportance response =
                mlServiceClient.globalImportanceVerified(

                        verifiedRequest(),

                        identity
                );

        assertNotNull(response);

        assertEquals(
                "TreeExplainer",
                response.metadata().explainerMethod()
        );

        assertEquals(
                "PROBABILITY",
                response.metadata().outputSpace()
        );

        assertEquals(
                "shap-probability-v1",
                response.metadata().explanationSchemaVersion()
        );

        assertEquals(
                "Mean Absolute SHAP",
                response.response().importance_method()
        );
    }

    @Test
    void shouldRejectGlobalImportanceWithoutIdentityHeaders() {

        mockServer.expect(
                        requestTo(
                                BASE_URL + "/global-importance"
                        )
                )

                .andRespond(
                        withSuccess(
                                globalImportanceJson(),
                                MediaType.APPLICATION_JSON
                        )
                );

        assertThrows(

                RestClientException.class,

                () -> mlServiceClient.globalImportanceVerified(

                        verifiedRequest(),

                        testIdentity()
                )
        );
    }

    @Test
    void shouldRejectGlobalImportanceWithWrongArtifactHash() {

        HttpHeaders headers =
                globalImportanceHeaders();

        headers.set(
                "X-Artifact-SHA256",
                "c".repeat(64)
        );

        mockServer.expect(
                        requestTo(
                                BASE_URL + "/global-importance"
                        )
                )

                .andRespond(

                        withSuccess(
                                globalImportanceJson(),
                                MediaType.APPLICATION_JSON
                        ).headers(headers)
                );

        assertThrows(

                RestClientException.class,

                () -> mlServiceClient.globalImportanceVerified(

                        verifiedRequest(),

                        testIdentity()
                )
        );
    }

    @Test
    void shouldRejectMissingGlobalExplanationMetadata() {

        HttpHeaders headers =
                globalImportanceHeaders();

        headers.remove(
                "X-Explanation-Output-Space"
        );

        mockServer.expect(
                        requestTo(
                                BASE_URL + "/global-importance"
                        )
                )

                .andRespond(

                        withSuccess(
                                globalImportanceJson(),
                                MediaType.APPLICATION_JSON
                        ).headers(headers)
                );

        assertThrows(

                RestClientException.class,

                () -> mlServiceClient.globalImportanceVerified(

                        verifiedRequest(),

                        testIdentity()
                )
        );
    }

    @Test
    void shouldRejectMalformedGlobalImportanceJson() {

        mockServer.expect(
                        requestTo(
                                BASE_URL + "/global-importance"
                        )
                )

                .andRespond(

                        withSuccess(
                                "{invalid-json",
                                MediaType.APPLICATION_JSON
                        ).headers(globalImportanceHeaders())
                );

        assertThrows(

                RestClientException.class,

                () -> mlServiceClient.globalImportanceVerified(

                        verifiedRequest(),

                        testIdentity()
                )
        );
    }

    @Test
    void shouldRejectGlobalImportanceIdentityConflict() {

        mockServer.expect(
                        requestTo(
                                BASE_URL + "/global-importance"
                        )
                )

                .andRespond(

                        withStatus(HttpStatus.CONFLICT)

                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )

                                .body("""
                                    {
                                        "detail":
                                        "Model identity mismatch"
                                    }
                                    """)
                );

        assertThrows(

                RestClientException.class,

                () -> mlServiceClient.globalImportanceVerified(

                        verifiedRequest(),

                        testIdentity()
                )
        );
    }
}