
package com.sdp.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "datasets")
public class Dataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "project_id",
            nullable = false,
            updatable = false
    )
    private Project project;

    @Column(
            name = "dataset_name",
            nullable = false,
            length = 200,
            updatable = false
    )
    private String datasetName;

    @Column(
            name = "project_version",
            nullable = false,
            length = 100,
            updatable = false
    )
    private String projectVersion;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "source_type",
            nullable = false,
            length = 30,
            updatable = false
    )
    private SourceType sourceType;

    @Column(
            name = "source_filename",
            length = 255,
            updatable = false
    )
    private String sourceFilename;

    @Column(
            name = "metric_schema_version",
            nullable = false,
            length = 50,
            updatable = false
    )
    private String metricSchemaVersion;

    @Column(
            name = "content_sha256",
            nullable = false,
            length = 64,
            columnDefinition = "CHAR(64)",
            updatable = false
    )
    private String contentSha256;

    @Column(
            name = "total_components",
            nullable = false,
            updatable = false
    )
    private int totalComponents;

    @Column(
            name = "actual_labels_available",
            nullable = false,
            updatable = false
    )
    private boolean actualLabelsAvailable;

    @Column(
            name = "actual_defective",
            updatable = false
    )
    private Integer actualDefective;

    @Column(
            name = "actual_non_defective",
            updatable = false
    )
    private Integer actualNonDefective;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    protected Dataset() {
    }

    public Dataset(
            Project project,
            String datasetName,
            String projectVersion,
            SourceType sourceType,
            String sourceFilename,
            String metricSchemaVersion,
            String contentSha256,
            int totalComponents,
            boolean actualLabelsAvailable,
            Integer actualDefective,
            Integer actualNonDefective
    ) {

        this.project = project;
        this.datasetName = datasetName;
        this.projectVersion = projectVersion;
        this.sourceType = sourceType;
        this.sourceFilename = sourceFilename;

        this.metricSchemaVersion =
                metricSchemaVersion;

        this.contentSha256 = contentSha256;

        this.totalComponents = totalComponents;

        this.actualLabelsAvailable =
                actualLabelsAvailable;

        this.actualDefective = actualDefective;

        this.actualNonDefective =
                actualNonDefective;
    }

    @PrePersist
    private void onCreate() {

        this.createdAt =
                LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public String getDatasetName() {
        return datasetName;
    }

    public String getProjectVersion() {
        return projectVersion;
    }

    public SourceType getSourceType() {
        return sourceType;
    }

    public String getSourceFilename() {
        return sourceFilename;
    }

    public String getMetricSchemaVersion() {
        return metricSchemaVersion;
    }

    public String getContentSha256() {
        return contentSha256;
    }

    public int getTotalComponents() {
        return totalComponents;
    }

    public boolean isActualLabelsAvailable() {
        return actualLabelsAvailable;
    }

    public Integer getActualDefective() {
        return actualDefective;
    }

    public Integer getActualNonDefective() {
        return actualNonDefective;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
