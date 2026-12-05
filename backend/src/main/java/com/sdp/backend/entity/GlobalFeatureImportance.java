
package com.sdp.backend.entity;

import com.sdp.backend.util.MetricSchema;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.temporal.ChronoUnit;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

@Entity
@Table(name = "global_feature_importance")
public class GlobalFeatureImportance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "analysis_id",
            nullable = false,
            updatable = false
    )
    private AnalysisRun analysis;

    @Column(
            name = "feature_name",
            nullable = false,
            length = 50,
            updatable = false
    )
    private String featureName;

    @Column(
            name = "mean_absolute_shap",
            nullable = false,
            updatable = false
    )
    private double meanAbsoluteShap;

    @Column(
            name = "importance_rank",
            nullable = false,
            updatable = false
    )
    private int importanceRank;

    @Column(
            name = "importance_method",
            nullable = false,
            length = 100,
            updatable = false
    )
    private String importanceMethod;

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
            name = "evaluated_components",
            nullable = false,
            updatable = false
    )
    private int evaluatedComponents;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    protected GlobalFeatureImportance() {
    }

    public GlobalFeatureImportance(
            AnalysisRun analysis,
            String featureName,
            double meanAbsoluteShap,
            int importanceRank,
            String importanceMethod,
            ExplanationOutputSpace outputSpace,
            String explainerMethod,
            String explainerVersion,
            String explanationSchemaVersion,
            int evaluatedComponents
    ) {

        Objects.requireNonNull(
                analysis,
                "Analysis is required"
        );

        Objects.requireNonNull(
                outputSpace,
                "Explanation output space is required"
        );

        if (analysis.getId() == null) {

            throw new IllegalArgumentException(
                    "Analysis must already be persisted"
            );
        }

        if (analysis.getStatus()
                != AnalysisStatus.COMPLETED) {

            throw new IllegalStateException(
                    "Global importance requires "
                            + "a completed analysis"
            );
        }

        if (!MetricSchema.isSupportedFeature(
                featureName
        )) {

            throw new IllegalArgumentException(
                    "Unsupported feature: " + featureName
            );
        }

        if (!Double.isFinite(meanAbsoluteShap)
                || meanAbsoluteShap < 0) {

            throw new IllegalArgumentException(
                    "Invalid mean absolute SHAP value"
            );
        }

        if (importanceRank <= 0
                || importanceRank
                > analysis.getModel()
                .getNumberOfFeatures()) {

            throw new IllegalArgumentException(
                    "Invalid feature importance rank"
            );
        }

        if (evaluatedComponents
                != analysis.getTotalComponents()) {

            throw new IllegalArgumentException(
                    "Global importance must cover "
                            + "the entire analyzed dataset"
            );
        }

        if (!"Mean Absolute SHAP".equals(
                importanceMethod
        )) {

            throw new IllegalArgumentException(
                    "Unsupported importance method"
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

        this.analysis = analysis;
        this.featureName = featureName;
        this.meanAbsoluteShap = meanAbsoluteShap;
        this.importanceRank = importanceRank;
        this.importanceMethod = importanceMethod;
        this.outputSpace = outputSpace;
        this.explainerMethod = explainerMethod;
        this.explainerVersion = explainerVersion;

        this.explanationSchemaVersion =
                explanationSchemaVersion;

        this.evaluatedComponents =
                evaluatedComponents;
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
                LocalDateTime.now(ZoneOffset.UTC)
                        .truncatedTo(ChronoUnit.MICROS);
    }

    public Long getId() {
        return id;
    }

    public AnalysisRun getAnalysis() {
        return analysis;
    }

    public String getFeatureName() {
        return featureName;
    }

    public double getMeanAbsoluteShap() {
        return meanAbsoluteShap;
    }

    public int getImportanceRank() {
        return importanceRank;
    }

    public String getImportanceMethod() {
        return importanceMethod;
    }

    public ExplanationOutputSpace getOutputSpace() {
        return outputSpace;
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

    public int getEvaluatedComponents() {
        return evaluatedComponents;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
