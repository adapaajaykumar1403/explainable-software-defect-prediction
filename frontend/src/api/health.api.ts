import apiClient from './client'

import type {
    BackendHealthResponse,
    MlHealthResponse,
} from '../types/health'

export async function getBackendHealth():
    Promise<BackendHealthResponse> {

    const response =
        await apiClient.get<BackendHealthResponse>(
            '/health',
            { timeout: 5000 },
        )

    return response.data
}

export async function getMlHealth():
    Promise<MlHealthResponse> {

    const response =
        await apiClient.get<MlHealthResponse>(
            '/ml/health',
            { timeout: 10000 },
        )

    return response.data
}