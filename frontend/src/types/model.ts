export interface ModelIdentity {
    model_key: string
    model_version: string
    artifact_sha256: string
    config_sha256: string
}

export interface ModelMetadata extends ModelIdentity {
    model_name: string
    algorithm: string
    training_dataset: string
    number_of_features: number
    classification_threshold: number
    metric_schema_version: string
    artifact_reference: string
}

export interface ModelResponse extends ModelMetadata {
    id: number
    is_active: boolean
    created_at: string
}

export interface LiveModelInfoResponse extends ModelMetadata {
    features: string[]
    class_labels: Record<string, string>
}