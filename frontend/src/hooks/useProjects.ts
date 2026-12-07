import {
    useQuery,
    useMutation,
    useQueryClient,
} from '@tanstack/react-query'

import {
    getProjects,
    getProject,
    createProject,
} from '../api/projects.api'

export const projectKeys = {
    all: ['projects'] as const,

    lists: () =>
        [...projectKeys.all, 'list'] as const,

    details: () =>
        [...projectKeys.all, 'detail'] as const,

    detail: (projectId: number) =>
        [...projectKeys.details(), projectId] as const,
}

export function useProjects() {

    return useQuery({
        queryKey: projectKeys.lists(),
        queryFn: getProjects,
    })
}

export function useProject(projectId: number) {

    return useQuery({
        queryKey: projectKeys.detail(projectId),

        queryFn: () => getProject(projectId),

        enabled:
            Number.isSafeInteger(projectId) &&
            projectId > 0,
    })
}

export function useCreateProject() {

    const queryClient = useQueryClient()

    return useMutation({

        mutationFn: createProject,

        retry: false,

        onSuccess: async (project) => {

            queryClient.setQueryData(
                projectKeys.detail(project.id),
                project,
            )

            await queryClient.invalidateQueries({
                queryKey: projectKeys.lists(),
            })
        },
    })
}