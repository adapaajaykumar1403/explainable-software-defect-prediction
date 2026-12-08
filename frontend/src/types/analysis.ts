export type AnalysisStatus =
    | 'RUNNING'
    | 'COMPLETED'
    | 'FAILED'

export interface AnalysisResponse {
    id: number
    dataset_id: number
    dataset_name: string
    model_id: number
    model_name: string
    model_version: string
    classification_threshold: number
    status: AnalysisStatus
    total_components: number
    predicted_defective: number | null
    predicted_non_defective: number | null
    started_at: string
    completed_at: string | null
    execution_time_ms: number | null
    failure_reason: string | null
}

export interface CreateAnalysisRequest {
    model_id: number
}

export interface ExecuteAnalysisRequest {
    datasetId: number
    modelId: number
}

export interface PredictionResponse {
    id: number
    analysis_id: number
    component_id: number
    component: string
    component_order: number
    defect_probability: number
    predicted_defect: 0 | 1
    prediction_label: 'Defective' | 'Non-defective'
    risk_rank: number
    actual_defect_label: 0 | 1 | null
}