
package com.sdp.backend.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

@Entity
@Table(name = "component_explanations")
public class ComponentExplanation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "prediction_id",
            nullable = false,
            unique = true,
            updatable = false
    )
    private PredictionResult prediction;

    @Column(
            name = "base_value",
            nullable = false,
            updatable = false
    )
    private double baseValue;

    @Column(
            name = "reconstructed_value",
            nullable = false,
            updatable = false
    )
    private double reconstructedValue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(
            name = "output_space",
            nullable = false,
            length = 30,
            updatable = false
    )
    private ExplanationOutputSpace outputSpace;

    @Column(
            name = "explanation_valid",
            nullable = false,
            updatable = false
    )
    private boolean explanationValid;

    @Column(
            name = "explainer_method",
            nullable = false,
            length = 100,
            updatable = false
    )
    private String explainerMethod;

    @Column(
            name = "explainer_version",
            nullable = false,
            length = 100,
            updatable = false
    )
    private String explainerVersion;

    @Column(
            name = "explanation_schema_version",
            nullable = false,
            length = 50,
            updatable = false
    )
    private String explanationSchemaVersion;

    @Column(
            name = "number_of_features",
            nullable = false,
            updatable = false
    )
    private int numberOfFeatures;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    protected ComponentExplanation() {
    }

    public ComponentExplanation(
            PredictionResult prediction,
            double baseValue,
            double reconstructedValue,
            ExplanationOutputSpace outputSpace,
            String explainerMethod,
            String explainerVersion,
            String explanationSchemaVersion,
            int numberOfFeatures
    ) {

        Objects.requireNonNull(
                prediction,
                "Prediction is required"
        );

        Objects.requireNonNull(
                outputSpace,
                "Explanation output space is required"
        );

        if (prediction.getId() == null) {

            throw new IllegalArgumentException(
                    "Prediction must already be persisted"
            );
        }

        if (prediction.getAnalysis().getStatus()
                != AnalysisStatus.COMPLETED) {

            throw new IllegalStateException(
                    "Only completed analyses can be explained"
            );
        }

        if (!Double.isFinite(baseValue)
                || !Double.isFinite(reconstructedValue)) {

            throw new IllegalArgumentException(
                    "Explanation values must be finite"
            );
        }

        if (outputSpace
                == ExplanationOutputSpace.PROBABILITY) {

            if (baseValue < 0 || baseValue > 1
                    || reconstructedValue < -1e-8
                    || reconstructedValue > 1 + 1e-8) {

                throw new IllegalArgumentException(
                        "Invalid probability-space explanation"
                );
            }

            if (Math.abs(
                    reconstructedValue
                            - prediction.getDefectProbability()
            ) > 1e-8) {

                throw new IllegalArgumentException(
                        "Explanation does not match "
                                + "stored prediction"
                );
            }
        }

        if (numberOfFeatures <= 0
                || numberOfFeatures
                != prediction.getAnalysis()
                .getModel()
                .getNumberOfFeatures()) {

            throw new IllegalArgumentException(
                    "Invalid explanation feature count"
            );
        }

        validateText(
                explainerMethod,
                100,
                "Explainer method"
        );

        validateText(
                explainerVersion,
                100,
                "Explainer version"
        );

        validateText(
                explanationSchemaVersion,
                50,
                "Explanation schema version"
        );

        this.prediction = prediction;
        this.baseValue = baseValue;
        this.reconstructedValue = reconstructedValue;
        this.outputSpace = outputSpace;
        this.explainerMethod = explainerMethod;
        this.explainerVersion = explainerVersion;
        this.explanationSchemaVersion =
                explanationSchemaVersion;

        this.numberOfFeatures = numberOfFeatures;

        this.explanationValid = true;
    }

    private static void validateText(
            String value,
            int maxLength,
            String field
    ) {

        if (value == null
                || value.isBlank()
                || value.length() > maxLength) {

            throw new IllegalArgumentException(
                    field + " is invalid"
            );
        }
    }

    @PrePersist
    private void onCreate() {

        this.createdAt =
                LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() {
        return id;
    }

    public PredictionResult getPrediction() {
        return prediction;
    }

    public double getBaseValue() {
        return baseValue;
    }

    public double getReconstructedValue() {
        return reconstructedValue;
    }

    public ExplanationOutputSpace getOutputSpace() {
        return outputSpace;
    }

    public boolean isExplanationValid() {
        return explanationValid;
    }

    public String getExplainerMethod() {
        return explainerMethod;
    }

    public String getExplainerVersion() {
        return explainerVersion;
    }

    public String getExplanationSchemaVersion() {
        return explanationSchemaVersion;
    }

    public int getNumberOfFeatures() {
        return numberOfFeatures;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
