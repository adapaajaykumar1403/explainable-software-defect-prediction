import {
    QueryClient,
    QueryClientProvider,
} from '@tanstack/react-query'

import type { ReactNode } from 'react'

const queryClient = new QueryClient({
    defaultOptions: {
        queries: {
            staleTime: 30_000,
            retry: 1,
            refetchOnWindowFocus: false,
        },

        mutations: {
            retry: false,
        },
    },
})

interface AppProvidersProps {
    children: ReactNode
}

export default function AppProviders({
                                         children,
                                     }: AppProvidersProps) {

    return (
        <QueryClientProvider client={queryClient}>
            {children}
        </QueryClientProvider>
    )
}