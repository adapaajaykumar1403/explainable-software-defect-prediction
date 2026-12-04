
-- =========================================
-- Table 1: Software projects
-- =========================================

CREATE TABLE projects (

                          id BIGINT NOT NULL AUTO_INCREMENT,

                          project_name VARCHAR(150) NOT NULL,

                          description TEXT NULL,

                          created_at DATETIME(6) NOT NULL,

                          updated_at DATETIME(6) NOT NULL,

                          CONSTRAINT pk_projects
                              PRIMARY KEY (id),

                          CONSTRAINT uk_projects_name
                              UNIQUE (project_name)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- =========================================
-- Table 2: Software metric snapshots
-- =========================================

CREATE TABLE datasets (

                          id BIGINT NOT NULL AUTO_INCREMENT,

                          project_id BIGINT NOT NULL,

                          dataset_name VARCHAR(200) NOT NULL,

                          project_version VARCHAR(100) NOT NULL,

                          source_type VARCHAR(30) NOT NULL,

                          source_filename VARCHAR(255) NULL,

                          metric_schema_version VARCHAR(50) NOT NULL,

                          content_sha256 CHAR(64) NOT NULL,

                          total_components INT NOT NULL,

                          actual_labels_available BOOLEAN NOT NULL,

                          actual_defective INT NULL,

                          actual_non_defective INT NULL,

                          created_at DATETIME(6) NOT NULL,

                          CONSTRAINT pk_datasets
                              PRIMARY KEY (id),

                          CONSTRAINT fk_datasets_project
                              FOREIGN KEY (project_id)
                                  REFERENCES projects(id)
                                  ON DELETE RESTRICT,

                          CONSTRAINT uk_dataset_content
                              UNIQUE (
                                      project_id,
                                      project_version,
                                      source_type,
                                      metric_schema_version,
                                      content_sha256
                                  ),

                          CONSTRAINT chk_dataset_source_type
                              CHECK (
                                  source_type IN (
                                                  'CSV_UPLOAD',
                                                  'PROJECT_UPLOAD',
                                                  'GIT_REPOSITORY'
                                      )
                                  ),

                          CONSTRAINT chk_dataset_component_count
                              CHECK (total_components > 0),

                          CONSTRAINT chk_dataset_label_counts
                              CHECK (
                                  (
                                      actual_labels_available = TRUE
                                          AND actual_defective IS NOT NULL
                                          AND actual_non_defective IS NOT NULL
                                          AND actual_defective >= 0
                                          AND actual_non_defective >= 0
                                          AND actual_defective + actual_non_defective
                                          = total_components
                                      )
                                      OR
                                  (
                                      actual_labels_available = FALSE
                                          AND actual_defective IS NULL
                                          AND actual_non_defective IS NULL
                                      )
                                  ),

                          INDEX idx_datasets_project_created (
        project_id,
        created_at
    )

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;


-- =========================================
-- Table 3: Component-level software metrics
-- =========================================

CREATE TABLE dataset_components (

                                    id BIGINT NOT NULL AUTO_INCREMENT,

                                    dataset_id BIGINT NOT NULL,

                                    component_name VARCHAR(500)
                                        COLLATE utf8mb4_0900_bin NOT NULL,

                                    component_order INT NOT NULL,

    -- Software engineering metrics

                                    wmc DOUBLE NOT NULL,

                                    dit DOUBLE NOT NULL,

                                    noc DOUBLE NOT NULL,

                                    cbo DOUBLE NOT NULL,

                                    rfc DOUBLE NOT NULL,

                                    lcom DOUBLE NOT NULL,

                                    ca DOUBLE NOT NULL,

                                    ce DOUBLE NOT NULL,

                                    npm DOUBLE NOT NULL,

                                    lcom3 DOUBLE NOT NULL,

                                    loc DOUBLE NOT NULL,

                                    dam DOUBLE NOT NULL,

                                    moa DOUBLE NOT NULL,

                                    mfa DOUBLE NOT NULL,

                                    cam DOUBLE NOT NULL,

                                    ic DOUBLE NOT NULL,

                                    cbm DOUBLE NOT NULL,

                                    amc DOUBLE NOT NULL,

                                    max_cc DOUBLE NOT NULL,

                                    avg_cc DOUBLE NOT NULL,

    -- Optional ground-truth defect label

                                    actual_defect_label INT NULL,

                                    CONSTRAINT pk_dataset_components
                                        PRIMARY KEY (id),

                                    CONSTRAINT fk_components_dataset
                                        FOREIGN KEY (dataset_id)
                                            REFERENCES datasets(id)
                                            ON DELETE RESTRICT,

                                    CONSTRAINT uk_dataset_component_name
                                        UNIQUE (dataset_id, component_name),

                                    CONSTRAINT uk_dataset_component_order
                                        UNIQUE (dataset_id, component_order),

                                    CONSTRAINT chk_component_order
                                        CHECK (component_order >= 0),

                                    CONSTRAINT chk_component_actual_label
                                        CHECK (
                                            actual_defect_label IS NULL
                                                OR actual_defect_label IN (0, 1)
                                            )

) ENGINE=InnoDB
  ROW_FORMAT=DYNAMIC
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
