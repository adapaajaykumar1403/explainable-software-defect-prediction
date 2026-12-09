import {
    useMutation,
    useQuery,
    useQueryClient,
} from '@tanstack/react-query'

import {
    getGlobalImportance,
    generateGlobalImportance,
} from '../api/explanations.api'

export const explanationKeys = {

    all: ['explanations'] as const,

    global: (analysisId: number) =>
        ['explanations', 'global', analysisId] as const,
}

export function useGlobalImportance(
    analysisId: number,
    enabled = true,
) {

    return useQuery({

        queryKey:
            explanationKeys.global(analysisId),

        queryFn: () =>
            getGlobalImportance(analysisId),

        enabled:
            Number.isSafeInteger(analysisId) &&
            analysisId > 0 &&
            enabled,

        staleTime: 60_000,

        retry: false,

    })
}

export function useGenerateGlobalImportance() {

    const queryClient = useQueryClient()

    return useMutation({

        mutationFn: generateGlobalImportance,

        retry: false,

        onSuccess: (response, analysisId) => {

            queryClient.setQueryData(

                explanationKeys.global(analysisId),

                response.global_importance,

            )
        },

        onError: async (_error, analysisId) => {

            // A request might fail on the client after
            // the backend has already persisted results.

            await queryClient.invalidateQueries({

                queryKey:
                    explanationKeys.global(analysisId),

            })
        },

    })
}