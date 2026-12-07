import apiClient from './client'

import type {
    ProjectResponse,
    CreateProjectRequest,
} from '../types/project'

export async function getProjects():
    Promise<ProjectResponse[]> {

    const response =
        await apiClient.get<ProjectResponse[]>('/projects')

    return response.data
}

export async function getProject(
    projectId: number,
): Promise<ProjectResponse> {

    const response =
        await apiClient.get<ProjectResponse>(
            `/projects/${projectId}`,
        )

    return response.data
}

export async function createProject(
    request: CreateProjectRequest,
): Promise<ProjectResponse> {

    const response =
        await apiClient.post<ProjectResponse>(
            '/projects',
            request,
        )

    return response.data
}