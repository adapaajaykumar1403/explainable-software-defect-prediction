import { LoaderCircle } from 'lucide-react'

interface LoadingStateProps {
    message?: string
}

export default function LoadingState({
                                         message = 'Loading...',
                                     }: LoadingStateProps) {

    return (

        <div
            role="status"
            className="flex min-h-48 flex-col items-center justify-center rounded-xl border border-slate-200 bg-white p-8"
        >

            <LoaderCircle className="h-8 w-8 animate-spin text-blue-600" />

            <p className="mt-4 text-sm font-medium text-slate-500">
                {message}
            </p>

        </div>
    )
}