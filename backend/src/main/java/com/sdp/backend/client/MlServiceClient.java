
package com.sdp.backend.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.sdp.backend.dto.ml.PrioritizationResponse;
import com.sdp.backend.dto.ml.ExplanationRequest;
import com.sdp.backend.dto.ml.ExplanationResponse;
import com.sdp.backend.dto.ml.GlobalImportanceResponse;
import com.sdp.backend.dto.ml.PredictionRequest;
import com.sdp.backend.dto.ml.PredictionResponse;

import com.sdp.backend.util.StrictGlobalImportanceReader;
import com.sdp.backend.dto.analysis.ModelIdentity;
import com.sdp.backend.dto.analysis.VerifiedPrioritizationResponse;
import com.sdp.backend.dto.explanation.VerifiedGlobalImportance;
import com.sdp.backend.dto.explanation.VerifiedGlobalImportanceResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;

import com.sdp.backend.dto.model.DeployedModelInfo;
import org.springframework.http.MediaType;

import java.util.Map;

import com.sdp.backend.dto.explanation.ExplanationMetadata;
import com.sdp.backend.dto.explanation.VerifiedExplanation;
import com.sdp.backend.dto.explanation.VerifiedExplanationResponse;






@Component
public class MlServiceClient {

    private final RestClient mlRestClient;

    public MlServiceClient(RestClient mlRestClient) {

        this.mlRestClient = mlRestClient;
    }

    public Map<String, Object> getHealth() {

        return mlRestClient.get()
                .uri("/health")
                .retrieve()
                .body(
                        new ParameterizedTypeReference<
                                Map<String, Object>>() {}
                );
    }

    public Map<String, Object> getModelInfo() {

        return mlRestClient.get()
                .uri("/model-info")
                .retrieve()
                .body(
                        new ParameterizedTypeReference<
                                Map<String, Object>>() {}
                );
    }


    public PredictionResponse predict(
            PredictionRequest predictionRequest
    ) {

        return mlRestClient.post()
                .uri("/predict")
                .contentType(MediaType.APPLICATION_JSON)
                .body(predictionRequest)
                .retrieve()
                .body(PredictionResponse.class);
    }


    public PrioritizationResponse prioritize(
            PredictionRequest request
    ) {

        return mlRestClient.post()
                .uri("/prioritize")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(PrioritizationResponse.class);
    }


    public ExplanationResponse explain(
            ExplanationRequest request
    ) {

        return mlRestClient.post()
                .uri("/explain")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ExplanationResponse.class);
    }


    public GlobalImportanceResponse globalImportance(
            PredictionRequest request
    ) {

        return mlRestClient.post()
                .uri("/global-importance")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(GlobalImportanceResponse.class);
    }

    public DeployedModelInfo getDeployedModelInfo() {

        return mlRestClient
                .get()
                .uri("/model-info")
                .retrieve()
                .body(DeployedModelInfo.class);
    }


    public VerifiedPrioritizationResponse prioritizeVerified(
            PredictionRequest request,
            ModelIdentity identity
    ) {

        ResponseEntity<VerifiedPrioritizationResponse> response =
                mlRestClient
                        .post()
                        .uri("/prioritize")
                        .contentType(MediaType.APPLICATION_JSON)

                        .header(
                                "X-Model-Key",
                                identity.modelKey()
                        )

                        .header(
                                "X-Model-Version",
                                identity.modelVersion()
                        )

                        .header(
                                "X-Artifact-SHA256",
                                identity.artifactSha256()
                        )

                        .header(
                                "X-Config-SHA256",
                                identity.configSha256()
                        )

                        .body(request)

                        .retrieve()

                        .onStatus(
                                status -> status.value()
                                        == HttpStatus.CONFLICT.value(),

                                (httpRequest, httpResponse) -> {

                                    throw new RestClientException(
                                            "Deployed ML model identity mismatch"
                                    );
                                }
                        )

                        .toEntity(
                                VerifiedPrioritizationResponse.class
                        );

        verifyResponseHeader(
                response,
                "X-Model-Key",
                identity.modelKey()
        );

        verifyResponseHeader(
                response,
                "X-Model-Version",
                identity.modelVersion()
        );

        verifyResponseHeader(
                response,
                "X-Artifact-SHA256",
                identity.artifactSha256()
        );

        verifyResponseHeader(
                response,
                "X-Config-SHA256",
                identity.configSha256()
        );

        VerifiedPrioritizationResponse body =
                response.getBody();

        if (body == null) {

            throw new RestClientException(
                    "Empty ML prioritization response"
            );
        }

        return body;
    }


    private void verifyResponseHeader(
            ResponseEntity<?> response,
            String header,
            String expected
    ) {

        String actual =
                response.getHeaders().getFirst(header);

        if (!expected.equals(actual)) {

            throw new RestClientException(
                    "ML response identity mismatch: "
                            + header
            );
        }
    }


    public VerifiedExplanation explainVerified(
            ExplanationRequest request,
            ModelIdentity identity
    ) {

        ResponseEntity<VerifiedExplanationResponse> response =
                mlRestClient
                        .post()
                        .uri("/explain")
                        .contentType(MediaType.APPLICATION_JSON)

                        .header(
                                "X-Model-Key",
                                identity.modelKey()
                        )

                        .header(
                                "X-Model-Version",
                                identity.modelVersion()
                        )

                        .header(
                                "X-Artifact-SHA256",
                                identity.artifactSha256()
                        )

                        .header(
                                "X-Config-SHA256",
                                identity.configSha256()
                        )

                        .body(request)

                        .retrieve()

                        .onStatus(
                                status -> status.value()
                                        == HttpStatus.CONFLICT.value(),

                                (httpRequest, httpResponse) -> {

                                    throw new RestClientException(
                                            "Deployed ML model "
                                                    + "identity mismatch"
                                    );
                                }
                        )

                        .toEntity(
                                VerifiedExplanationResponse.class
                        );

        verifyResponseHeader(
                response,
                "X-Model-Key",
                identity.modelKey()
        );

        verifyResponseHeader(
                response,
                "X-Model-Version",
                identity.modelVersion()
        );

        verifyResponseHeader(
                response,
                "X-Artifact-SHA256",
                identity.artifactSha256()
        );

        verifyResponseHeader(
                response,
                "X-Config-SHA256",
                identity.configSha256()
        );

        ExplanationMetadata metadata =
                new ExplanationMetadata(

                        requireExplanationHeader(
                                response,
                                "X-Explainer-Method"
                        ),

                        requireExplanationHeader(
                                response,
                                "X-Explainer-Version"
                        ),

                        requireExplanationHeader(
                                response,
                                "X-Explanation-Output-Space"
                        ),

                        requireExplanationHeader(
                                response,
                                "X-Explanation-Schema-Version"
                        )
                );

        VerifiedExplanationResponse body =
                response.getBody();

        if (body == null) {

            throw new RestClientException(
                    "Empty ML explanation response"
            );
        }

        return new VerifiedExplanation(
                metadata,
                body
        );
    }

    private String requireExplanationHeader(
            ResponseEntity<?> response,
            String header
    ) {

        String value =
                response.getHeaders().getFirst(header);

        if (value == null || value.isBlank()) {

            throw new RestClientException(
                    "Missing explanation metadata header: "
                            + header
            );
        }

        return value;
    }
    public VerifiedGlobalImportance globalImportanceVerified(
            PredictionRequest request,
            ModelIdentity identity
    ) {

        ResponseEntity<String> response  =
                mlRestClient
                        .post()
                        .uri("/global-importance")
                        .contentType(MediaType.APPLICATION_JSON)

                        .header(
                                "X-Model-Key",
                                identity.modelKey()
                        )

                        .header(
                                "X-Model-Version",
                                identity.modelVersion()
                        )

                        .header(
                                "X-Artifact-SHA256",
                                identity.artifactSha256()
                        )

                        .header(
                                "X-Config-SHA256",
                                identity.configSha256()
                        )

                        .body(request)

                        .retrieve()

                        .onStatus(
                                status -> status.value()
                                        == HttpStatus.CONFLICT.value(),

                                (httpRequest, httpResponse) -> {

                                    throw new RestClientException(
                                            "Deployed ML model "
                                                    + "identity mismatch"
                                    );
                                }
                        )

                        .toEntity(String.class);

        verifyResponseHeader(
                response,
                "X-Model-Key",
                identity.modelKey()
        );

        verifyResponseHeader(
                response,
                "X-Model-Version",
                identity.modelVersion()
        );

        verifyResponseHeader(
                response,
                "X-Artifact-SHA256",
                identity.artifactSha256()
        );

        verifyResponseHeader(
                response,
                "X-Config-SHA256",
                identity.configSha256()
        );

        ExplanationMetadata metadata =
                new ExplanationMetadata(

                        requireExplanationHeader(
                                response,
                                "X-Explainer-Method"
                        ),

                        requireExplanationHeader(
                                response,
                                "X-Explainer-Version"
                        ),

                        requireExplanationHeader(
                                response,
                                "X-Explanation-Output-Space"
                        ),

                        requireExplanationHeader(
                                response,
                                "X-Explanation-Schema-Version"
                        )
                );

        VerifiedGlobalImportanceResponse body =
                StrictGlobalImportanceReader.read(
                        response.getBody()
                );

        if (body == null) {

            throw new RestClientException(
                    "Empty ML global importance response"
            );
        }

        return new VerifiedGlobalImportance(
                metadata,
                body
        );
    }

}
