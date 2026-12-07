import { useQuery } from '@tanstack/react-query'

import {
    getBackendHealth,
    getMlHealth,
} from '../api/health.api'

export function useBackendHealth() {

    return useQuery({
        queryKey: ['health', 'backend'],

        queryFn: getBackendHealth,

        refetchInterval: 15_000,

        staleTime: 10_000,

        retry: false,
    })
}

export function useMlHealth() {

    return useQuery({
        queryKey: ['health', 'ml'],

        queryFn: getMlHealth,

        refetchInterval: 15_000,

        staleTime: 10_000,

        retry: false,
    })
}