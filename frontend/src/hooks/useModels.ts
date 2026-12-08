import { useQuery } from '@tanstack/react-query'

import {
    getModels,
    getModel,
    getLiveModelInfo,
} from '../api/models.api'

export const modelKeys = {

    all: ['models'] as const,

    list: () =>
        ['models', 'list'] as const,

    detail: (modelId: number) =>
        ['models', 'detail', modelId] as const,

    live: () =>
        ['models', 'live'] as const,
}

export function useModels() {

    return useQuery({

        queryKey: modelKeys.list(),

        queryFn: getModels,

    })
}

export function useModel(modelId: number) {

    return useQuery({

        queryKey: modelKeys.detail(modelId),

        queryFn: () => getModel(modelId),

        enabled:
            Number.isSafeInteger(modelId) &&
            modelId > 0,

    })
}

export function useLiveModelInfo() {

    return useQuery({

        queryKey: modelKeys.live(),

        queryFn: getLiveModelInfo,

        staleTime: 10_000,

        refetchInterval: 15_000,

        retry: false,

    })
}