
package com.sdp.backend.entity;

import com.sdp.backend.dto.ml.ComponentInput;
import com.sdp.backend.dto.ml.SoftwareMetrics;

import jakarta.persistence.*;

@Entity
@Table(name = "dataset_components")
public class DatasetComponent {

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

    @Column(
            name = "component_name",
            nullable = false,
            length = 500,
            updatable = false
    )
    private String componentName;

    @Column(
            name = "component_order",
            nullable = false,
            updatable = false
    )
    private int componentOrder;

    @Embedded
    private MetricValues metrics;

    @Column(
            name = "actual_defect_label",
            updatable = false
    )
    private Integer actualDefectLabel;

    protected DatasetComponent() {
    }

    public DatasetComponent(
            Dataset dataset,
            String componentName,
            int componentOrder,
            SoftwareMetrics metrics,
            Integer actualDefectLabel
    ) {

        this.dataset = dataset;

        this.componentName = componentName;

        this.componentOrder = componentOrder;

        this.metrics = new MetricValues(metrics);

        this.actualDefectLabel = actualDefectLabel;
    }

    public Long getId() {
        return id;
    }

    public Dataset getDataset() {
        return dataset;
    }

    public String getComponentName() {
        return componentName;
    }

    public int getComponentOrder() {
        return componentOrder;
    }

    public MetricValues getMetrics() {
        return metrics;
    }

    public Integer getActualDefectLabel() {
        return actualDefectLabel;
    }

    public ComponentInput toComponentInput() {

        return new ComponentInput(
                componentName,
                metrics.toSoftwareMetrics()
        );
    }
}
