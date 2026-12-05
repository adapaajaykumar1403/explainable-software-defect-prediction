
-- =========================================
-- Table 4: Trained ML model registry
-- =========================================

CREATE TABLE ml_models (

                           id BIGINT NOT NULL AUTO_INCREMENT,

                           model_key VARCHAR(80) NOT NULL,

                           model_name VARCHAR(150) NOT NULL,

                           algorithm VARCHAR(40) NOT NULL,

                           model_version VARCHAR(50) NOT NULL,

                           training_dataset VARCHAR(500) NOT NULL,

                           number_of_features INT NOT NULL,

                           classification_threshold DOUBLE NOT NULL,

                           metric_schema_version VARCHAR(50) NOT NULL,

                           artifact_reference VARCHAR(500) NOT NULL,

                           artifact_sha256 CHAR(64) NOT NULL,

                           config_sha256 CHAR(64) NOT NULL,

                           is_active BOOLEAN NOT NULL,

                           created_at DATETIME(6) NOT NULL,

                           CONSTRAINT pk_ml_models
                               PRIMARY KEY (id),

                           CONSTRAINT uk_model_version
                               UNIQUE (model_key, model_version),

                           CONSTRAINT chk_model_algorithm
                               CHECK (
                                   algorithm IN (
                                                 'RANDOM_FOREST',
                                                 'DECISION_TREE',
                                                 'XGBOOST',
                                                 'LOGISTIC_REGRESSION'
                                       )
                                   ),

                           CONSTRAINT chk_model_threshold
                               CHECK (
                                   classification_threshold >= 0
                                       AND classification_threshold <= 1
                                   ),

                           CONSTRAINT chk_model_features
                               CHECK (number_of_features > 0),

                           INDEX idx_models_active (is_active)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

-- =========================================
-- Table 5: Model analysis execution history
-- =========================================

CREATE TABLE analysis_runs (

                               id BIGINT NOT NULL AUTO_INCREMENT,

                               dataset_id BIGINT NOT NULL,

                               model_id BIGINT NOT NULL,

                               classification_threshold DOUBLE NOT NULL,

                               status VARCHAR(20) NOT NULL,

                               total_components INT NOT NULL,

                               predicted_defective INT NULL,

                               predicted_non_defective INT NULL,

                               started_at DATETIME(6) NOT NULL,

                               completed_at DATETIME(6) NULL,

                               execution_time_ms BIGINT NULL,

                               failure_reason VARCHAR(1000) NULL,

                               CONSTRAINT pk_analysis_runs
                                   PRIMARY KEY (id),

                               CONSTRAINT fk_analysis_dataset
                                   FOREIGN KEY (dataset_id)
                                       REFERENCES datasets(id)
                                       ON DELETE RESTRICT,

                               CONSTRAINT fk_analysis_model
                                   FOREIGN KEY (model_id)
                                       REFERENCES ml_models(id)
                                       ON DELETE RESTRICT,

                               CONSTRAINT uk_analysis_dataset_identity
                                   UNIQUE (id, dataset_id),

                               CONSTRAINT chk_analysis_threshold
                                   CHECK (
                                       classification_threshold >= 0
                                           AND classification_threshold <= 1
                                       ),

                               CONSTRAINT chk_analysis_status
                                   CHECK (
                                       status IN (
                                                  'RUNNING',
                                                  'COMPLETED',
                                                  'FAILED'
                                           )
                                       ),

                               CONSTRAINT chk_analysis_components
                                   CHECK (total_components > 0),

                               CONSTRAINT chk_analysis_execution_time
                                   CHECK (
                                       execution_time_ms IS NULL
                                           OR execution_time_ms >= 0
                                       ),

                               CONSTRAINT chk_analysis_completion_time
                                   CHECK (
                                       completed_at IS NULL
                                           OR completed_at >= started_at
                                       ),

                               CONSTRAINT chk_analysis_state
                                   CHECK (
                                       (
                                           status = 'RUNNING'
                                               AND predicted_defective IS NULL
                                               AND predicted_non_defective IS NULL
                                               AND completed_at IS NULL
                                               AND execution_time_ms IS NULL
                                               AND failure_reason IS NULL
                                           )
                                           OR
                                       (
                                           status = 'COMPLETED'
                                               AND predicted_defective IS NOT NULL
                                               AND predicted_non_defective IS NOT NULL
                                               AND predicted_defective >= 0
                                               AND predicted_non_defective >= 0
                                               AND predicted_defective
                                                       + predicted_non_defective
                                               = total_components
                                               AND completed_at IS NOT NULL
                                               AND execution_time_ms IS NOT NULL
                                               AND failure_reason IS NULL
                                           )
                                           OR
                                       (
                                           status = 'FAILED'
                                               AND predicted_defective IS NULL
                                               AND predicted_non_defective IS NULL
                                               AND completed_at IS NOT NULL
                                               AND execution_time_ms IS NOT NULL
                                               AND failure_reason IS NOT NULL
                                           )
                                       ),

                               INDEX idx_analysis_dataset_started (
        dataset_id,
        started_at
    ),

                               INDEX idx_analysis_model_started (
        model_id,
        started_at
    ),

                               INDEX idx_analysis_status (status)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
-- Support composite foreign keys that enforce
-- dataset consistency between analyses and components.

ALTER TABLE dataset_components

    ADD CONSTRAINT uk_component_dataset_identity
        UNIQUE (id, dataset_id);


-- =========================================
-- Table 6: Component prediction results
-- =========================================

CREATE TABLE prediction_results (

                                    id BIGINT NOT NULL AUTO_INCREMENT,

                                    analysis_id BIGINT NOT NULL,

                                    component_id BIGINT NOT NULL,

                                    dataset_id BIGINT NOT NULL,

                                    defect_probability DOUBLE NOT NULL,

                                    predicted_defect INT NOT NULL,

                                    risk_rank INT NOT NULL,

                                    CONSTRAINT pk_prediction_results
                                        PRIMARY KEY (id),

                                    CONSTRAINT fk_prediction_analysis
                                        FOREIGN KEY (analysis_id, dataset_id)
                                            REFERENCES analysis_runs(id, dataset_id)
                                            ON DELETE RESTRICT,

                                    CONSTRAINT fk_prediction_component
                                        FOREIGN KEY (component_id, dataset_id)
                                            REFERENCES dataset_components(id, dataset_id)
                                            ON DELETE RESTRICT,

                                    CONSTRAINT uk_analysis_component
                                        UNIQUE (analysis_id, component_id),

                                    CONSTRAINT uk_analysis_risk_rank
                                        UNIQUE (analysis_id, risk_rank),

                                    CONSTRAINT chk_prediction_probability
                                        CHECK (
                                            defect_probability >= 0
                                                AND defect_probability <= 1
                                            ),

                                    CONSTRAINT chk_prediction_class
                                        CHECK (predicted_defect IN (0, 1)),

                                    CONSTRAINT chk_prediction_rank
                                        CHECK (risk_rank > 0),

                                    INDEX idx_prediction_component (component_id),

                                    INDEX idx_prediction_analysis_class (
        analysis_id,
        predicted_defect
    )

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
