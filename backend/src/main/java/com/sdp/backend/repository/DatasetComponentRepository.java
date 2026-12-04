
package com.sdp.backend.repository;

import com.sdp.backend.entity.DatasetComponent;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DatasetComponentRepository
        extends JpaRepository<DatasetComponent, Long> {

    List<DatasetComponent>
    findByDataset_IdOrderByComponentOrderAsc(
            Long datasetId
    );

    long countByDataset_Id(Long datasetId);
}
