
package com.sdp.backend.entity;

import com.sdp.backend.util.MetricSchema;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "shap_feature_contributions")
public class ShapFeatureContribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "explanation_id",
            nullable = false,
            updatable = false
    )
    private ComponentExplanation explanation;

    @Column(
            name = "feature_name",
            nullable = false,
            length = 50,
            updatable = false
    )
    private String featureName;

    @Column(
            name = "shap_value",
            nullable = false,
            updatable = false
    )
    private double shapValue;

    protected ShapFeatureContribution() {
    }

    public ShapFeatureContribution(
            ComponentExplanation explanation,
            String featureName,
            double shapValue
    ) {

        Objects.requireNonNull(
                explanation,
                "Explanation is required"
        );

        if (explanation.getId() == null) {

            throw new IllegalArgumentException(
                    "Explanation must already be persisted"
            );
        }

        if (!MetricSchema.isSupportedFeature(
                featureName
        )) {

            throw new IllegalArgumentException(
                    "Unsupported feature: " + featureName
            );
        }

        if (!Double.isFinite(shapValue)) {

            throw new IllegalArgumentException(
                    "SHAP value must be finite"
            );
        }

        this.explanation = explanation;
        this.featureName = featureName;
        this.shapValue = shapValue;
    }

    public Long getId() {
        return id;
    }

    public ComponentExplanation getExplanation() {
        return explanation;
    }

    public String getFeatureName() {
        return featureName;
    }

    public double getShapValue() {
        return shapValue;
    }

    public double getAbsoluteShap() {

        return Math.abs(shapValue);
    }

    public String getImpact() {

        if (shapValue > 0) {

            return "Increases explained model output";
        }

        if (shapValue < 0) {

            return "Decreases explained model output";
        }

        return "No impact";
    }
}
