import {
    useMutation,
    useQuery,
    useQueryClient,
} from '@tanstack/react-query'

import {
    executeAnalysis,
    getDatasetAnalyses,
    getAnalysis,
    getAnalysisPredictions,
    getAnalysisRankings,
} from '../api/analyses.api'

export const analysisKeys = {

    all: ['analyses'] as const,

    byDataset: (datasetId: number) =>
        ['analyses', 'dataset', datasetId] as const,

    detail: (analysisId: number) =>
        ['analyses', 'detail', analysisId] as const,

    predictions: (analysisId: number) =>
        ['analyses', 'predictions', analysisId] as const,

    rankings: (analysisId: number) =>
        ['analyses', 'rankings', analysisId] as const,
}

function validId(id: number): boolean {

    return Number.isSafeInteger(id) && id > 0
}

export function useDatasetAnalyses(datasetId: number) {

    return useQuery({

        queryKey: analysisKeys.byDataset(datasetId),

        queryFn: () => getDatasetAnalyses(datasetId),

        enabled: validId(datasetId),

    })
}

export function useAnalysis(analysisId: number) {

    return useQuery({

        queryKey: analysisKeys.detail(analysisId),

        queryFn: () => getAnalysis(analysisId),

        enabled: validId(analysisId),

        refetchInterval: (query) =>
            query.state.data?.status === 'RUNNING'
                ? 3000
                : false,

    })
}

export function useAnalysisPredictions(
    analysisId: number,
    enabled = true,
) {

    return useQuery({

        queryKey: analysisKeys.predictions(analysisId),

        queryFn: () =>
            getAnalysisPredictions(analysisId),

        enabled: validId(analysisId) && enabled,

    })
}

export function useAnalysisRankings(
    analysisId: number,
    enabled = true,
) {

    return useQuery({

        queryKey: analysisKeys.rankings(analysisId),

        queryFn: () =>
            getAnalysisRankings(analysisId),

        enabled: validId(analysisId) && enabled,

    })
}

export function useExecuteAnalysis() {

    const queryClient = useQueryClient()

    return useMutation({

        mutationFn: executeAnalysis,

        retry: false,

        onSuccess: (analysis) => {

            queryClient.setQueryData(
                analysisKeys.detail(analysis.id),
                analysis,
            )
        },

        onSettled: async (_data, _error, request) => {

            await queryClient.invalidateQueries({

                queryKey: analysisKeys.byDataset(
                    request.datasetId,
                ),

            })
        },

    })
}