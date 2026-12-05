
package com.sdp.backend.repository;

import com.sdp.backend.entity.ComponentExplanation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComponentExplanationRepository
        extends JpaRepository<ComponentExplanation, Long> {

    Optional<ComponentExplanation>
    findByPrediction_Id(Long predictionId);

    boolean existsByPrediction_Id(Long predictionId);

    List<ComponentExplanation>
    findByPrediction_Analysis_IdOrderByCreatedAtDescIdDesc(
            Long analysisId
    );

    long countByPrediction_Analysis_Id(
            Long analysisId
    );
}
