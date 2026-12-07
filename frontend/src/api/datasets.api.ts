import apiClient from './client'

import type {
    DatasetPreviewResponse,
    DatasetResponse,
    DatasetComponentResponse,
    UploadDatasetRequest,
    DatasetUploadResponse,
} from '../types/dataset'



export async function previewDataset(
    file: File,
): Promise<DatasetPreviewResponse> {

    const formData = new FormData()

    formData.append('file', file)

    const response =
        await apiClient.post<DatasetPreviewResponse>(
            '/datasets/preview',
            formData,
        )

    return response.data
}

export async function getProjectDatasets(
    projectId: number,
): Promise<DatasetResponse[]> {

    const response =
        await apiClient.get<DatasetResponse[]>(
            `/projects/${projectId}/datasets`,
        )

    return response.data
}

export async function getDataset(
    datasetId: number,
): Promise<DatasetResponse> {

    const response =
        await apiClient.get<DatasetResponse>(
            `/datasets/${datasetId}`,
        )

    return response.data
}

export async function getDatasetComponents(
    datasetId: number,
): Promise<DatasetComponentResponse[]> {

    const response =
        await apiClient.get<DatasetComponentResponse[]>(
            `/datasets/${datasetId}/components`,
        )

    return response.data
}

export async function uploadDataset(
    request: UploadDatasetRequest,
): Promise<DatasetUploadResponse> {

    const formData = new FormData()

    formData.append('dataset_name', request.datasetName)

    formData.append('project_version', request.projectVersion)

    formData.append('file', request.file)

    const response =
        await apiClient.post<DatasetUploadResponse>(
            `/projects/${request.projectId}/datasets`,
            formData,
        )

    const result = response.data

    // Validate the essential upload response fields.

    if (
        !result ||
        typeof result.duplicate !== 'boolean' ||
        typeof result.message !== 'string' ||
        !result.dataset ||
        !Number.isSafeInteger(result.dataset.id) ||
        result.dataset.id <= 0 ||
        result.dataset.project_id !== request.projectId ||
        typeof result.dataset.dataset_name !== 'string' ||
        !Number.isSafeInteger(result.dataset.total_components) ||
        result.dataset.total_components <= 0
    ) {

        throw new Error(
            'The backend returned an invalid dataset upload response. ' +
            'Check the stored dataset list before submitting again.',
        )
    }

    return result
}