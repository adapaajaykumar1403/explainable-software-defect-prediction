import axios from 'axios'

import type { ApiErrorResponse } from '../types/common'

export interface NormalizedApiError {
    status: number | null
    code: string
    message: string
    fieldErrors: Record<string, string>
}

export function normalizeApiError(
    error: unknown,
): NormalizedApiError {

    if (axios.isAxiosError<ApiErrorResponse>(error)) {

        if (error.code === 'ECONNABORTED'
            || error.code === 'ETIMEDOUT') {

            return {
                status: null,
                code: 'REQUEST_TIMEOUT',
                message: 'The request timed out. Check the operation status before retrying.',
                fieldErrors: {},
            }
        }

        if (!error.response) {

            return {
                status: null,
                code: 'NETWORK_ERROR',
                message: 'Unable to connect to the backend server.',
                fieldErrors: {},
            }
        }

        const data = error.response.data

        return {
            status: error.response.status,

            code:
                typeof data?.error === 'string'
                    ? data.error
                    : 'API_ERROR',

            message:
                typeof data?.message === 'string'
                    ? data.message
                    : 'The backend request failed.',

            fieldErrors: data?.field_errors ?? {},
        }
    }

    return {
        status: null,
        code: 'UNEXPECTED_ERROR',

        message:
            error instanceof Error
                ? error.message
                : 'An unexpected error occurred.',

        fieldErrors: {},
    }
}