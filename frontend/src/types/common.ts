export interface ApiErrorResponse {
    status: number
    error: string
    message: string
    path: string
    field_errors: Record<string, string>
}