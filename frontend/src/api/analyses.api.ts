import apiClient from './client'

import type {
    AnalysisResponse,
    CreateAnalysisRequest,
    ExecuteAnalysisRequest,
    PredictionResponse,
} from '../types/analysis'

export async function executeAnalysis(
    request: ExecuteAnalysisRequest,
): Promise<AnalysisResponse> {

    const payload: CreateAnalysisRequest = {
        model_id: request.modelId,
    }

    const response =
        await apiClient.post<AnalysisResponse>(
            `/datasets/${request.datasetId}/analyses`,
            payload,
        )

    const analysis = response.data

    // Validate essential response fields before
    // updating the cache or navigating.

    if (
        !analysis ||
        !Number.isSafeInteger(analysis.id) ||
        analysis.id <= 0 ||
        analysis.dataset_id !== request.datasetId ||
        analysis.model_id !== request.modelId ||
        !['RUNNING', 'COMPLETED', 'FAILED'].includes(
            analysis.status,
        )
    ) {

        throw new Error(
            'The backend returned an unexpected analysis response. ' +
            'Check the analysis history before submitting again.',
        )
    }

    return analysis
}

export async function getDatasetAnalyses(
    datasetId: number,
): Promise<AnalysisResponse[]> {

    const response =
        await apiClient.get<AnalysisResponse[]>(
            `/datasets/${datasetId}/analyses`,
        )

    return response.data
}

export async function getAnalysis(
    analysisId: number,
): Promise<AnalysisResponse> {

    const response =
        await apiClient.get<AnalysisResponse>(
            `/analyses/${analysisId}`,
        )

    return response.data
}

export async function getAnalysisPredictions(
    analysisId: number,
): Promise<PredictionResponse[]> {

    const response =
        await apiClient.get<PredictionResponse[]>(
            `/analyses/${analysisId}/predictions`,
        )

    return response.data
}

export async function getAnalysisRankings(
    analysisId: number,
): Promise<PredictionResponse[]> {

    const response =
        await apiClient.get<PredictionResponse[]>(
            `/analyses/${analysisId}/rankings`,
        )

    return response.data
}