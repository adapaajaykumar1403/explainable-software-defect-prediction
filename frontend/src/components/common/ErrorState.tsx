import {
    AlertCircle,
    RefreshCw,
} from 'lucide-react'

import {
    normalizeApiError,
} from '../../utils/api-error'

interface ErrorStateProps {
    error: unknown
    onRetry?: () => void
}

export default function ErrorState({
                                       error,
                                       onRetry,
                                   }: ErrorStateProps) {

    const normalized = normalizeApiError(error)

    return (

        <div
            role="alert"
            className="rounded-xl border border-red-200 bg-red-50 p-5"
        >

            <div className="flex items-start gap-3">

                <AlertCircle className="mt-0.5 h-5 w-5 shrink-0 text-red-600" />

                <div className="min-w-0 flex-1">

                    <h3 className="font-semibold text-red-800">
                        Request Failed
                    </h3>

                    <p className="mt-2 break-words text-sm text-red-700">
                        {normalized.message}
                    </p>

                    <p className="mt-2 text-xs text-red-500">
                        Error code: {normalized.code}
                    </p>

                    {Object.keys(normalized.fieldErrors).length > 0 && (

                        <ul className="mt-3 list-disc space-y-1 pl-5 text-sm text-red-700">

                            {Object.entries(
                                normalized.fieldErrors,
                            ).map(([field, message]) => (

                                <li key={field} className="break-words">

                                    <strong>{field}:</strong> {message}

                                </li>

                            ))}

                        </ul>

                    )}

                    {onRetry && (

                        <button
                            type="button"
                            onClick={onRetry}
                            className="mt-4 inline-flex items-center gap-2 rounded-lg border border-red-300 bg-white px-3 py-2 text-sm font-medium text-red-700 hover:bg-red-100"
                        >

                            <RefreshCw className="h-4 w-4" />

                            Try Again

                        </button>

                    )}

                </div>

            </div>

        </div>

    )
}