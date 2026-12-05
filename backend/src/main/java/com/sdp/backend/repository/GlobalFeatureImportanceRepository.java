
package com.sdp.backend.repository;

import com.sdp.backend.entity.GlobalFeatureImportance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GlobalFeatureImportanceRepository
        extends JpaRepository<GlobalFeatureImportance, Long> {

    List<GlobalFeatureImportance>
    findByAnalysis_IdOrderByImportanceRankAsc(
            Long analysisId
    );

    long countByAnalysis_Id(Long analysisId);

    boolean existsByAnalysis_Id(Long analysisId);
}
