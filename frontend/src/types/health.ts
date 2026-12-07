export interface BackendHealthResponse {
    status: string
}

export interface MlHealthResponse {
    status: string
    model_loaded: boolean
    explainer_loaded: boolean
}