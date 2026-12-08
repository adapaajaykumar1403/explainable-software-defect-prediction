import apiClient from './client'

import type {
    ModelResponse,
    LiveModelInfoResponse,
} from '../types/model'

export async function getModels(): Promise<ModelResponse[]> {

    const response =
        await apiClient.get<ModelResponse[]>('/models')

    return response.data
}

export async function getModel(
    modelId: number,
): Promise<ModelResponse> {

    const response =
        await apiClient.get<ModelResponse>(
            `/models/${modelId}`,
        )

    return response.data
}

export async function getLiveModelInfo():
    Promise<LiveModelInfoResponse> {

    const response =
        await apiClient.get<LiveModelInfoResponse>(
            '/ml/model-info',
            { timeout: 10_000 },
        )

    return response.data
}