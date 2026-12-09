export interface GlobalFeatureImportanceItem {
    importance_id: number
    rank: number
    feature: string
    mean_absolute_shap: number
    created_at: string
}

export interface GlobalImportanceResponse {
    analysis_id: number
    dataset_id: number
    model_id: number

    model_name: string
    model_version: string
    training_dataset: string

    classification_threshold: number

    total_components: number
    number_of_features: number

    importance_method: string
    output_space: string

    explainer_method: string
    explainer_version: string
    explanation_schema_version: string

    feature_importance: GlobalFeatureImportanceItem[]
}

export interface GlobalImportanceGenerationResponse {
    newly_generated: boolean
    message: string
    global_importance: GlobalImportanceResponse
}