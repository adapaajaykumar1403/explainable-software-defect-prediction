
package com.sdp.backend.repository;

import com.sdp.backend.entity.Dataset;
import com.sdp.backend.entity.SourceType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DatasetRepository
        extends JpaRepository<Dataset, Long> {

    List<Dataset>
    findByProject_IdOrderByCreatedAtDescIdDesc(
            Long projectId
    );

    Optional<Dataset>
    findByProject_IdAndProjectVersionAndSourceTypeAndMetricSchemaVersionAndContentSha256(
            Long projectId,
            String projectVersion,
            SourceType sourceType,
            String metricSchemaVersion,
            String contentSha256
    );
}
