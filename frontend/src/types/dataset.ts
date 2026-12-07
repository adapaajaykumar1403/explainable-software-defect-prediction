import type {
    ComponentInput,
    SoftwareMetrics,
} from './metrics'

export interface DatasetPreviewResponse {
    file_name: string
    total_components: number
    number_of_features: number
    actual_labels_available: boolean
    actual_defective: number | null
    actual_non_defective: number | null
    sample_components: ComponentInput[]
}

export interface DatasetResponse {
    id: number
    project_id: number
    dataset_name: string
    project_version: string
    source_type: string
    source_filename: string
    metric_schema_version: string
    content_sha256: string
    total_components: number
    actual_labels_available: boolean
    actual_defective: number | null
    actual_non_defective: number | null
    created_at: string
}

export interface DatasetComponentResponse {
    id: number
    component: string
    component_order: number
    metrics: SoftwareMetrics
    actual_defect_label: 0 | 1 | null
}

export interface UploadDatasetRequest {
    projectId: number
    datasetName: string
    projectVersion: string
    file: File
}

export interface DatasetUploadResponse {
    duplicate: boolean
    message: string
    dataset: DatasetResponse
}