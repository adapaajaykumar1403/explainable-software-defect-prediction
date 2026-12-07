export interface ProjectResponse {
    id: number
    project_name: string
    description: string | null
    created_at: string
    updated_at: string
}

export interface CreateProjectRequest {
    project_name: string
    description: string
}