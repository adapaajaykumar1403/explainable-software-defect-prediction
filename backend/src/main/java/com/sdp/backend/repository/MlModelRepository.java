package com.sdp.backend.repository;

import com.sdp.backend.entity.MlModel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MlModelRepository
        extends JpaRepository<MlModel, Long> {

    Optional<MlModel> findByModelKeyAndModelVersion(
            String modelKey,
            String modelVersion
    );

    List<MlModel> findAllByOrderByCreatedAtDescIdDesc();

    List<MlModel> findByActiveTrueOrderByModelNameAsc();

    List<MlModel> findByModelKeyAndActiveTrue(
            String modelKey
    );
}