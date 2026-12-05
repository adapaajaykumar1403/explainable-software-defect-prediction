
package com.sdp.backend.entity;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "prediction_results")
public class PredictionResult {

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

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "component_id",
            nullable = false,
            updatable = false
    )
    private DatasetComponent component;

    @Column(
            name = "dataset_id",
            nullable = false,
            updatable = false
    )
    private Long datasetId;

    @Column(
            name = "defect_probability",
            nullable = false,
            updatable = false
    )
    private double defectProbability;

    @Column(
            name = "predicted_defect",
            nullable = false,
            updatable = false
    )
    private int predictedDefect;

    @Column(
            name = "risk_rank",
            nullable = false,
            updatable = false
    )
    private int riskRank;

    protected PredictionResult() {
    }

    public PredictionResult(
            AnalysisRun analysis,
            DatasetComponent component,
            double defectProbability,
            int predictedDefect,
            int riskRank
    ) {

        Objects.requireNonNull(
                analysis,
                "Analysis is required"
        );

        Objects.requireNonNull(
                component,
                "Component is required"
        );

        if (analysis.getId() == null
                || component.getId() == null) {

            throw new IllegalArgumentException(
                    "Analysis and component "
                            + "must already be persisted"
            );
        }

        if (analysis.getStatus()
                != AnalysisStatus.RUNNING) {

            throw new IllegalStateException(
                    "Predictions can only be added "
                            + "to a running analysis"
            );
        }

        Long analysisDatasetId =
                analysis.getDataset().getId();

        Long componentDatasetId =
                component.getDataset().getId();

        if (analysisDatasetId == null
                || !Objects.equals(
                analysisDatasetId,
                componentDatasetId
        )) {

            throw new IllegalArgumentException(
                    "Component does not belong "
                            + "to the analysis dataset"
            );
        }

        if (!Double.isFinite(defectProbability)
                || defectProbability < 0
                || defectProbability > 1) {

            throw new IllegalArgumentException(
                    "Invalid defect probability"
            );
        }

        if (predictedDefect != 0
                && predictedDefect != 1) {

            throw new IllegalArgumentException(
                    "Invalid predicted defect class"
            );
        }

        int expectedClass =
                defectProbability
                        >= analysis.getClassificationThreshold()
                        ? 1 : 0;

        if (predictedDefect != expectedClass) {

            throw new IllegalArgumentException(
                    "Prediction class does not match "
                            + "the analysis threshold"
            );
        }

        if (riskRank <= 0
                || riskRank
                > analysis.getTotalComponents()) {

            throw new IllegalArgumentException(
                    "Invalid risk rank"
            );
        }

        this.analysis = analysis;

        this.component = component;

        this.datasetId = analysisDatasetId;

        this.defectProbability =
                defectProbability;

        this.predictedDefect = predictedDefect;

        this.riskRank = riskRank;
    }

    public Long getId() {
        return id;
    }

    public AnalysisRun getAnalysis() {
        return analysis;
    }

    public DatasetComponent getComponent() {
        return component;
    }

    public Long getDatasetId() {
        return datasetId;
    }

    public double getDefectProbability() {
        return defectProbability;
    }

    public int getPredictedDefect() {
        return predictedDefect;
    }

    public int getRiskRank() {
        return riskRank;
    }

    public String getPredictionLabel() {

        return predictedDefect == 1
                ? "Defective"
                : "Non-defective";
    }
}
