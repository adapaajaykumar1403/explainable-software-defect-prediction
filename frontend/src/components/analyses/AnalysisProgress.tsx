import { LoaderCircle } from 'lucide-react'

export default function AnalysisProgress() {

    return (

        <section
            role="status"
            aria-live="polite"
            className="rounded-xl border border-blue-200 bg-blue-50 p-6"
        >

            <div className="flex items-start gap-4">

                <LoaderCircle className="h-7 w-7 shrink-0 animate-spin text-blue-600" />

                <div>

                    <h3 className="font-semibold text-blue-900">
                        Analysis in Progress
                    </h3>

                    <p className="mt-2 text-sm leading-relaxed text-blue-800">

                        Waiting for the backend to execute defect
                        prediction and persist the analysis results.

                    </p>

                    <p className="mt-3 text-xs text-blue-700">

                        Please do not submit another analysis or
                        close this page while the request is pending.

                    </p>

                </div>

            </div>

        </section>
    )
}