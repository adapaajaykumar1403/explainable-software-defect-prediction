package com.sdp.backend.repository;

import com.sdp.backend.entity.PredictionResult;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PredictionResultRepository
        extends JpaRepository<PredictionResult, Long> {

    List<PredictionResult>
    findByAnalysis_IdOrderByRiskRankAsc(
            Long analysisId
    );

    List<PredictionResult>
    findByAnalysis_IdOrderByComponent_ComponentOrderAsc(
            Long analysisId
    );

    Optional<PredictionResult>
    findByAnalysis_IdAndComponent_Id(
            Long analysisId,
            Long componentId
    );

    long countByAnalysis_Id(Long analysisId);

    long countByAnalysis_IdAndPredictedDefect(
            Long analysisId,
            int predictedDefect
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p
        FROM PredictionResult p
        WHERE p.id = :id
        """)
    Optional<PredictionResult> findByIdForUpdate(
            @Param("id") Long id
    );
}