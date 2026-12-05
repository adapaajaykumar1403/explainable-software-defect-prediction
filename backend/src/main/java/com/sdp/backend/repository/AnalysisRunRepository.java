package com.sdp.backend.repository;

import com.sdp.backend.entity.AnalysisRun;
import com.sdp.backend.entity.AnalysisStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;



public interface AnalysisRunRepository
        extends JpaRepository<AnalysisRun, Long> {

    List<AnalysisRun>
    findByDataset_IdOrderByStartedAtDescIdDesc(
            Long datasetId
    );

    List<AnalysisRun>
    findByModel_IdOrderByStartedAtDescIdDesc(
            Long modelId
    );

    List<AnalysisRun> findByStatus(
            AnalysisStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AnalysisRun a WHERE a.id = :id")
    Optional<AnalysisRun> findByIdForUpdate(
            @Param("id") Long id
    );

//    @Lock(LockModeType.PESSIMISTIC_WRITE)
//    @Query("""
//        SELECT a
//        FROM AnalysisRun a
//        WHERE a.id = :analysisId
//        """)
//    Optional<AnalysisRun> findByIdForUpdate(
//            @Param("analysisId") Long analysisId
//    );
}