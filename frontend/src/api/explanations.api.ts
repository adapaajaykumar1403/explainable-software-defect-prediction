import axios from 'axios'

import apiClient from './client'

import type {
    GlobalImportanceResponse,
    GlobalImportanceGenerationResponse,
} from '../types/explanation'

export async function getGlobalImportance(
    analysisId: number,
): Promise<GlobalImportanceResponse | null> {

    try {

        const response =
            await apiClient.get<GlobalImportanceResponse>(
                `/analyses/${analysisId}/global-importance`,
            )

        return response.data

    } catch (error) {

        // This endpoint returns 404 when no stored
        // global explanation exists.

        if (
            axios.isAxiosError(error) &&
            error.response?.status === 404
        ) {
            return null
        }

        throw error
    }
}

export async function generateGlobalImportance(
    analysisId: number,
): Promise<GlobalImportanceGenerationResponse> {

    const response =
        await apiClient.post<GlobalImportanceGenerationResponse>(
            `/analyses/${analysisId}/global-importance`,
        )

    const result = response.data

    // Validate essential wrapper fields before
    // updating the React Query cache.

    if (
        !result ||
        typeof result.newly_generated !== 'boolean' ||
        typeof result.message !== 'string' ||
        !result.global_importance ||
        result.global_importance.analysis_id !== analysisId ||
        !Array.isArray(
            result.global_importance.feature_importance,
        )
    ) {

        throw new Error(
            'The backend returned an invalid global importance response. ' +
            'Check the stored explanation before generating again.',
        )
    }

    return result
}