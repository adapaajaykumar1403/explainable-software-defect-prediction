
package com.sdp.backend.integration;

import com.sdp.backend.client.MlServiceClient;

import com.sdp.backend.dto.model.*;

import com.sdp.backend.exception.ResourceConflictException;

import com.sdp.backend.repository.MlModelRepository;

import com.sdp.backend.service.ModelRegistryService;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.client.RestClientException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ModelRegistryIntegrationTest {

    @Autowired
    private ModelRegistryService modelRegistryService;

    @Autowired
    private MlModelRepository modelRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private MlServiceClient mlServiceClient;

    private DeployedModelInfo modelInfo;

    @BeforeEach
    void setup() {

        assertEquals(
                "software_defect_prediction_test",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()",
                        String.class
                )
        );

        modelInfo = ModelAnalysisTestFixtures.model(
                "test-" + UUID.randomUUID(),
                "a".repeat(64),
                "b".repeat(64),
                0.40
        );
    }

    @Test
    void shouldRegisterNewModel() {

        when(mlServiceClient.getDeployedModelInfo())
                .thenReturn(modelInfo);

        ModelSyncResponse response =
                modelRegistryService.synchronizeModel();

        assertTrue(response.newly_registered());

        assertNotNull(response.model().id());

        entityManager.flush();
        entityManager.clear();

        ModelResponse stored =
                modelRegistryService.getModel(
                        response.model().id()
                );

        assertEquals(
                modelInfo.model_version(),
                stored.model_version()
        );

        assertEquals(
                modelInfo.artifact_sha256(),
                stored.artifact_sha256()
        );

        assertEquals(
                modelInfo.config_sha256(),
                stored.config_sha256()
        );

        assertEquals(
                0.40,
                stored.classification_threshold(),
                1e-12
        );
    }

    @Test
    void shouldReuseRegisteredModel() {

        when(mlServiceClient.getDeployedModelInfo())
                .thenReturn(modelInfo);

        long before = modelRepository.count();

        ModelSyncResponse first =
                modelRegistryService.synchronizeModel();

        ModelSyncResponse second =
                modelRegistryService.synchronizeModel();

        assertTrue(first.newly_registered());

        assertFalse(second.newly_registered());

        assertNotNull(first.model().id());

        assertEquals(
                first.model().id(),
                second.model().id()
        );

        assertEquals(
                before + 1,
                modelRepository.count()
        );
    }

    @Test
    void shouldRejectChangedArtifactForSameVersion() {

        DeployedModelInfo changed =
                ModelAnalysisTestFixtures.model(
                        modelInfo.model_version(),
                        "c".repeat(64),
                        modelInfo.config_sha256(),
                        0.40
                );

        when(mlServiceClient.getDeployedModelInfo())
                .thenReturn(modelInfo, changed);

        modelRegistryService.synchronizeModel();

        assertThrows(
                ResourceConflictException.class,
                modelRegistryService::synchronizeModel
        );
    }

    @Test
    void shouldRegisterDifferentModelVersion() {

        DeployedModelInfo secondVersion =
                ModelAnalysisTestFixtures.model(
                        "test-" + UUID.randomUUID(),
                        "c".repeat(64),
                        "d".repeat(64),
                        0.45
                );

        when(mlServiceClient.getDeployedModelInfo())
                .thenReturn(modelInfo, secondVersion);

        ModelSyncResponse first =
                modelRegistryService.synchronizeModel();

        ModelSyncResponse second =
                modelRegistryService.synchronizeModel();

        assertTrue(first.newly_registered());

        assertTrue(second.newly_registered());

        assertNotEquals(
                first.model().id(),
                second.model().id()
        );

        assertEquals(
                0.45,
                second.model().classification_threshold(),
                1e-12
        );
    }

    @Test
    void shouldRejectIncompleteUpstreamMetadata() {

        long before = modelRepository.count();

        when(mlServiceClient.getDeployedModelInfo())
                .thenReturn(null);

        assertThrows(
                RestClientException.class,
                modelRegistryService::synchronizeModel
        );

        assertEquals(
                before,
                modelRepository.count()
        );
    }
}
