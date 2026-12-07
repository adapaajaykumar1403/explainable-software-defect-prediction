import {
    useMutation,
    useQuery,
    useQueryClient,
} from '@tanstack/react-query'

import {
    previewDataset,
    getProjectDatasets,
    getDataset,
    getDatasetComponents,
    uploadDataset,
} from '../api/datasets.api'

export const datasetKeys = {
    all: ['datasets'] as const,

    byProject: (projectId: number) =>
        ['datasets', 'project', projectId] as const,

    detail: (datasetId: number) =>
        ['datasets', 'detail', datasetId] as const,

    components: (datasetId: number) =>
        ['datasets', 'components', datasetId] as const,
}

export function useDatasetPreview() {

    return useMutation({
        mutationFn: previewDataset,
        retry: false,
    })
}

export function useProjectDatasets(
    projectId: number,
) {

    return useQuery({

        queryKey: datasetKeys.byProject(projectId),

        queryFn: () => getProjectDatasets(projectId),

        enabled:
            Number.isSafeInteger(projectId) &&
            projectId > 0,
    })
}

export function useDataset(datasetId: number) {

    return useQuery({

        queryKey: datasetKeys.detail(datasetId),

        queryFn: () => getDataset(datasetId),

        enabled:
            Number.isSafeInteger(datasetId) &&
            datasetId > 0,
    })
}

export function useDatasetComponents(
    datasetId: number,
) {

    return useQuery({

        queryKey: datasetKeys.components(datasetId),

        queryFn: () => getDatasetComponents(datasetId),

        enabled:
            Number.isSafeInteger(datasetId) &&
            datasetId > 0,
    })
}

export function useUploadDataset() {

    const queryClient = useQueryClient()

    return useMutation({

        mutationFn: uploadDataset,

        retry: false,

        onSuccess: async (response) => {

            const dataset = response.dataset

            queryClient.setQueryData(
                datasetKeys.detail(dataset.id),
                dataset,
            )

            await queryClient.invalidateQueries({

                queryKey: datasetKeys.byProject(
                    dataset.project_id,
                ),

            })
        },
    })
}