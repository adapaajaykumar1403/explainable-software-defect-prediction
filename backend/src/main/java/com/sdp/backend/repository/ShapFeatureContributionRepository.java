
package com.sdp.backend.repository;

import com.sdp.backend.entity.ShapFeatureContribution;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShapFeatureContributionRepository
        extends JpaRepository<ShapFeatureContribution, Long> {

    @Query("""
            SELECT s
            FROM ShapFeatureContribution s
            WHERE s.explanation.id = :explanationId
            ORDER BY ABS(s.shapValue) DESC,
                     s.featureName ASC
            """)
    List<ShapFeatureContribution>
    findContributionsByAbsoluteImportance(
            @Param("explanationId")
            Long explanationId
    );

    long countByExplanation_Id(Long explanationId);
}
