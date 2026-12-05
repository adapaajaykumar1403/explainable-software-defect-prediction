
package com.sdp.backend.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "analysis_runs")
public class AnalysisRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "dataset_id",
            nullable = false,
            updatable = false
    )
    private Dataset dataset;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "model_id",
            nullable = false,
            updatable = false
    )
    private MlModel model;

    @Column(
            name = "classification_threshold",
            nullable = false,
            updatable = false
    )
    private double classificationThreshold;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(
            name = "status",
            nullable = false,
            length = 20
    )
    private AnalysisStatus status;

    @Column(
            name = "total_components",
            nullable = false,
            updatable = false
    )
    private int totalComponents;

    @Column(name = "predicted_defective")
    private Integer predictedDefective;

    @Column(name = "predicted_non_defective")
    private Integer predictedNonDefective;

    @Column(
            name = "started_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Column(
            name = "failure_reason",
            length = 1000
    )
    private String failureReason;

    protected AnalysisRun() {
    }

    public AnalysisRun(
            Dataset dataset,
            MlModel model
    ) {

        if (dataset == null || model == null) {

            throw new IllegalArgumentException(
                    "Dataset and model are required"
            );
        }

        this.dataset = dataset;
        this.model = model;

        this.classificationThreshold =
                model.getClassificationThreshold();

        this.totalComponents =
                dataset.getTotalComponents();

        this.status = AnalysisStatus.RUNNING;

        this.startedAt =
                LocalDateTime.now(ZoneOffset.UTC);
    }

    public void markCompleted(
            int predictedDefective,
            int predictedNonDefective,
            long executionTimeMs
    ) {

        ensureRunning();

        if (predictedDefective < 0
                || predictedNonDefective < 0
                || (long) predictedDefective
                + predictedNonDefective
                != totalComponents) {

            throw new IllegalArgumentException(
                    "Invalid prediction summary"
            );
        }

        if (executionTimeMs < 0) {

            throw new IllegalArgumentException(
                    "Execution time cannot be negative"
            );
        }

        this.predictedDefective =
                predictedDefective;

        this.predictedNonDefective =
                predictedNonDefective;

        this.executionTimeMs = executionTimeMs;

        this.completedAt =
                LocalDateTime.now(ZoneOffset.UTC);

        this.failureReason = null;

        this.status = AnalysisStatus.COMPLETED;
    }

    public void markFailed(
            String failureReason,
            long executionTimeMs
    ) {

        ensureRunning();

        if (failureReason == null
                || failureReason.isBlank()
                || failureReason.length() > 1000) {

            throw new IllegalArgumentException(
                    "Invalid analysis failure reason"
            );
        }

        if (executionTimeMs < 0) {

            throw new IllegalArgumentException(
                    "Execution time cannot be negative"
            );
        }

        this.predictedDefective = null;

        this.predictedNonDefective = null;

        this.failureReason = failureReason;

        this.executionTimeMs = executionTimeMs;

        this.completedAt =
                LocalDateTime.now(ZoneOffset.UTC);

        this.status = AnalysisStatus.FAILED;
    }

    private void ensureRunning() {

        if (status != AnalysisStatus.RUNNING) {

            throw new IllegalStateException(
                    "Only a running analysis can "
                            + "change its execution status"
            );
        }
    }

    public Long getId() {
        return id;
    }

    public Dataset getDataset() {
        return dataset;
    }

    public MlModel getModel() {
        return model;
    }

    public double getClassificationThreshold() {
        return classificationThreshold;
    }

    public AnalysisStatus getStatus() {
        return status;
    }

    public int getTotalComponents() {
        return totalComponents;
    }

    public Integer getPredictedDefective() {
        return predictedDefective;
    }

    public Integer getPredictedNonDefective() {
        return predictedNonDefective;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
