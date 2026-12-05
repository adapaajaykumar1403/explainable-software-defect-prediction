
-- =========================================
-- Table 7: Individual component explanations
-- =========================================

CREATE TABLE component_explanations (

                                        id BIGINT NOT NULL AUTO_INCREMENT,

                                        prediction_id BIGINT NOT NULL,

                                        base_value DOUBLE NOT NULL,

                                        reconstructed_value DOUBLE NOT NULL,

                                        output_space VARCHAR(30) NOT NULL,

                                        explanation_valid BOOLEAN NOT NULL,

                                        explainer_method VARCHAR(100) NOT NULL,

                                        explainer_version VARCHAR(100) NOT NULL,

                                        explanation_schema_version VARCHAR(50) NOT NULL,

                                        number_of_features INT NOT NULL,

                                        created_at DATETIME(6) NOT NULL,

                                        CONSTRAINT pk_component_explanations
                                            PRIMARY KEY (id),

                                        CONSTRAINT fk_explanation_prediction
                                            FOREIGN KEY (prediction_id)
                                                REFERENCES prediction_results(id)
                                                ON DELETE RESTRICT,

                                        CONSTRAINT uk_explanation_prediction
                                            UNIQUE (prediction_id),

                                        CONSTRAINT chk_explanation_output_space
                                            CHECK (
                                                output_space IN (
                                                                 'PROBABILITY',
                                                                 'LOG_ODDS',
                                                                 'RAW_SCORE'
                                                    )
                                                ),

                                        CONSTRAINT chk_explanation_valid
                                            CHECK (explanation_valid = TRUE),

                                        CONSTRAINT chk_explanation_features
                                            CHECK (number_of_features > 0)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;



-- =========================================
-- Table 8: Individual SHAP feature values
-- =========================================

CREATE TABLE shap_feature_contributions (

                                            id BIGINT NOT NULL AUTO_INCREMENT,

                                            explanation_id BIGINT NOT NULL,

                                            feature_name VARCHAR(50)
                                                COLLATE utf8mb4_0900_bin NOT NULL,

                                            shap_value DOUBLE NOT NULL,

                                            CONSTRAINT pk_shap_feature_contributions
                                                PRIMARY KEY (id),

                                            CONSTRAINT fk_contribution_explanation
                                                FOREIGN KEY (explanation_id)
                                                    REFERENCES component_explanations(id)
                                                    ON DELETE RESTRICT,

                                            CONSTRAINT uk_explanation_feature
                                                UNIQUE (
                                                        explanation_id,
                                                        feature_name
                                                    ),

                                            CONSTRAINT chk_shap_feature_name
                                                CHECK (
                                                    feature_name IN (
                                                                     'wmc', 'dit', 'noc', 'cbo', 'rfc',
                                                                     'lcom', 'ca', 'ce', 'npm', 'lcom3',
                                                                     'loc', 'dam', 'moa', 'mfa', 'cam',
                                                                     'ic', 'cbm', 'amc', 'max_cc', 'avg_cc'
                                                        )
                                                    )

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- =========================================
-- Table 9: Global SHAP feature importance
-- =========================================

CREATE TABLE global_feature_importance (

                                           id BIGINT NOT NULL AUTO_INCREMENT,

                                           analysis_id BIGINT NOT NULL,

                                           feature_name VARCHAR(50)
                                               COLLATE utf8mb4_0900_bin NOT NULL,

                                           mean_absolute_shap DOUBLE NOT NULL,

                                           importance_rank INT NOT NULL,

                                           importance_method VARCHAR(100) NOT NULL,

                                           output_space VARCHAR(30) NOT NULL,

                                           explainer_method VARCHAR(100) NOT NULL,

                                           explainer_version VARCHAR(100) NOT NULL,

                                           explanation_schema_version VARCHAR(50) NOT NULL,

                                           evaluated_components INT NOT NULL,

                                           created_at DATETIME(6) NOT NULL,

                                           CONSTRAINT pk_global_feature_importance
                                               PRIMARY KEY (id),

                                           CONSTRAINT fk_global_importance_analysis
                                               FOREIGN KEY (analysis_id)
                                                   REFERENCES analysis_runs(id)
                                                   ON DELETE RESTRICT,

                                           CONSTRAINT uk_analysis_global_feature
                                               UNIQUE (
                                                       analysis_id,
                                                       feature_name
                                                   ),

                                           CONSTRAINT uk_analysis_importance_rank
                                               UNIQUE (
                                                       analysis_id,
                                                       importance_rank
                                                   ),

                                           CONSTRAINT chk_global_shap_value
                                               CHECK (mean_absolute_shap >= 0),

                                           CONSTRAINT chk_global_importance_rank
                                               CHECK (importance_rank > 0),

                                           CONSTRAINT chk_global_components
                                               CHECK (evaluated_components > 0),

                                           CONSTRAINT chk_global_output_space
                                               CHECK (
                                                   output_space IN (
                                                                    'PROBABILITY',
                                                                    'LOG_ODDS',
                                                                    'RAW_SCORE'
                                                       )
                                                   ),

                                           CONSTRAINT chk_global_feature_name
                                               CHECK (
                                                   feature_name IN (
                                                                    'wmc', 'dit', 'noc', 'cbo', 'rfc',
                                                                    'lcom', 'ca', 'ce', 'npm', 'lcom3',
                                                                    'loc', 'dam', 'moa', 'mfa', 'cam',
                                                                    'ic', 'cbm', 'amc', 'max_cc', 'avg_cc'
                                                       )
                                                   )

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
