
package com.sdp.backend.service;

import com.sdp.backend.dto.model.*;

import com.sdp.backend.entity.MlAlgorithm;
import com.sdp.backend.entity.MlModel;

import com.sdp.backend.exception.ResourceConflictException;
import com.sdp.backend.exception.ResourceNotFoundException;

import com.sdp.backend.repository.MlModelRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ModelRegistryTransactionService {

    private final MlModelRepository modelRepository;

    public ModelRegistryTransactionService(
            MlModelRepository modelRepository
    ) {

        this.modelRepository = modelRepository;
    }

    @Transactional
    public ModelSyncResponse registerOrVerify(
            DeployedModelInfo info
    ) {

        Optional<MlModel> existing =
                modelRepository
                        .findByModelKeyAndModelVersion(
                                info.model_key(),
                                info.model_version()
                        );

        if (existing.isPresent()) {

            MlModel model = existing.get();

            verifyIdentity(model, info);

            return new ModelSyncResponse(
                    false,
                    "Model version already registered",
                    toResponse(model)
            );
        }

        MlModel model = new MlModel(

                info.model_key(),

                info.model_name(),

                MlAlgorithm.valueOf(info.algorithm()),

                info.model_version(),

                info.training_dataset(),

                info.number_of_features(),

                info.classification_threshold(),

                info.metric_schema_version(),

                info.artifact_reference(),

                info.artifact_sha256(),

                info.config_sha256()
        );

        try {

            MlModel saved =
                    modelRepository.saveAndFlush(model);

            return new ModelSyncResponse(

                    true,

                    "Model registered successfully",

                    toResponse(saved)
            );

        } catch (DataIntegrityViolationException exception) {

            throw new ResourceConflictException(
                    "Model registration conflict. "
                            + "Retry synchronization."
            );
        }
    }

    public void verifyIdentity(
            MlModel model,
            DeployedModelInfo info
    ) {

        boolean matches =

                Objects.equals(
                        model.getModelKey(),
                        info.model_key()
                )

                        && Objects.equals(
                        model.getModelName(),
                        info.model_name()
                )

                        && Objects.equals(
                        model.getAlgorithm().name(),
                        info.algorithm()
                )

                        && Objects.equals(
                        model.getModelVersion(),
                        info.model_version()
                )

                        && Objects.equals(
                        model.getTrainingDataset(),
                        info.training_dataset()
                )

                        && model.getNumberOfFeatures()
                        == info.number_of_features()

                        && Double.compare(
                        model.getClassificationThreshold(),
                        info.classification_threshold()
                ) == 0

                        && Objects.equals(
                        model.getMetricSchemaVersion(),
                        info.metric_schema_version()
                )

                        && Objects.equals(
                        model.getArtifactReference(),
                        info.artifact_reference()
                )

                        && Objects.equals(
                        model.getArtifactSha256(),
                        info.artifact_sha256()
                )

                        && Objects.equals(
                        model.getConfigSha256(),
                        info.config_sha256()
                );

        if (!matches) {

            throw new ResourceConflictException(
                    "Deployed model identity does not "
                            + "match registered model version: "
                            + model.getModelKey()
                            + " "
                            + model.getModelVersion()
                            + ". Register changed artifacts "
                            + "under a new model version."
            );
        }
    }

    @Transactional(readOnly = true)
    public List<ModelResponse> getAllModels() {

        return modelRepository
                .findAllByOrderByCreatedAtDescIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ModelResponse getModel(Long id) {

        MlModel model = modelRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Model not found: " + id
                        )
                );

        return toResponse(model);
    }

    private ModelResponse toResponse(MlModel model) {

        return new ModelResponse(

                model.getId(),

                model.getModelKey(),

                model.getModelName(),

                model.getAlgorithm().name(),

                model.getModelVersion(),

                model.getTrainingDataset(),

                model.getNumberOfFeatures(),

                model.getClassificationThreshold(),

                model.getMetricSchemaVersion(),

                model.getArtifactReference(),

                model.getArtifactSha256(),

                model.getConfigSha256(),

                model.isActive(),

                model.getCreatedAt()
                        .toInstant(ZoneOffset.UTC)
        );
    }
}
