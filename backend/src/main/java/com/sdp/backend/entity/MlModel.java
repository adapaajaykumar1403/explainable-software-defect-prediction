
package com.sdp.backend.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "ml_models")
public class MlModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "model_key",
            nullable = false,
            length = 80,
            updatable = false
    )
    private String modelKey;

    @Column(
            name = "model_name",
            nullable = false,
            length = 150,
            updatable = false
    )
    private String modelName;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(
            name = "algorithm",
            nullable = false,
            length = 40,
            updatable = false
    )
    private MlAlgorithm algorithm;

    @Column(
            name = "model_version",
            nullable = false,
            length = 50,
            updatable = false
    )
    private String modelVersion;

    @Column(
            name = "training_dataset",
            nullable = false,
            length = 500,
            updatable = false
    )
    private String trainingDataset;

    @Column(
            name = "number_of_features",
            nullable = false,
            updatable = false
    )
    private int numberOfFeatures;

    @Column(
            name = "classification_threshold",
            nullable = false,
            updatable = false
    )
    private double classificationThreshold;

    @Column(
            name = "metric_schema_version",
            nullable = false,
            length = 50,
            updatable = false
    )
    private String metricSchemaVersion;

    @Column(
            name = "artifact_reference",
            nullable = false,
            length = 500,
            updatable = false
    )
    private String artifactReference;

    @Column(
            name = "artifact_sha256",
            nullable = false,
            length = 64,
            columnDefinition = "CHAR(64)",
            updatable = false
    )
    private String artifactSha256;

    @Column(
            name = "config_sha256",
            nullable = false,
            length = 64,
            columnDefinition = "CHAR(64)",
            updatable = false
    )
    private String configSha256;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    protected MlModel() {
    }

    public MlModel(
            String modelKey,
            String modelName,
            MlAlgorithm algorithm,
            String modelVersion,
            String trainingDataset,
            int numberOfFeatures,
            double classificationThreshold,
            String metricSchemaVersion,
            String artifactReference,
            String artifactSha256,
            String configSha256
    ) {

        this.modelKey = modelKey;
        this.modelName = modelName;
        this.algorithm = algorithm;
        this.modelVersion = modelVersion;
        this.trainingDataset = trainingDataset;
        this.numberOfFeatures = numberOfFeatures;

        this.classificationThreshold =
                classificationThreshold;

        this.metricSchemaVersion =
                metricSchemaVersion;

        this.artifactReference = artifactReference;
        this.artifactSha256 = artifactSha256;
        this.configSha256 = configSha256;

        this.active = true;
    }

    @PrePersist
    private void onCreate() {

        this.createdAt =
                LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() {
        return id;
    }

    public String getModelKey() {
        return modelKey;
    }

    public String getModelName() {
        return modelName;
    }

    public MlAlgorithm getAlgorithm() {
        return algorithm;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public String getTrainingDataset() {
        return trainingDataset;
    }

    public int getNumberOfFeatures() {
        return numberOfFeatures;
    }

    public double getClassificationThreshold() {
        return classificationThreshold;
    }

    public String getMetricSchemaVersion() {
        return metricSchemaVersion;
    }

    public String getArtifactReference() {
        return artifactReference;
    }

    public String getArtifactSha256() {
        return artifactSha256;
    }

    public String getConfigSha256() {
        return configSha256;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}
