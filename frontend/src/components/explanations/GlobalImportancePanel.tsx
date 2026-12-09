import {
    Brain,
    Database,
    LoaderCircle,
    RefreshCw,
    CheckCircle,
} from 'lucide-react'

import type {
    AnalysisResponse,
} from '../../types/analysis'

import {
    useGlobalImportance,
    useGenerateGlobalImportance,
} from '../../hooks/useExplanations'

import {
    validateGlobalImportance,
} from '../../utils/explanations'

import LoadingState from '../common/LoadingState'

import ErrorState from '../common/ErrorState'

import GlobalImportanceResults from './GlobalImportanceResults'

interface GlobalImportancePanelProps {
    analysis: AnalysisResponse
}

export default function GlobalImportancePanel({
                                                  analysis,
                                              }: GlobalImportancePanelProps) {

    const importanceQuery = useGlobalImportance(

        analysis.id,

        analysis.status === 'COMPLETED',

    )

    const generationMutation =
        useGenerateGlobalImportance()

    const busy = generationMutation.isPending

    function handleGenerate() {

        if (
            busy ||
            analysis.status !== 'COMPLETED' ||
            importanceQuery.isFetching ||
            !importanceQuery.isSuccess ||
            importanceQuery.data !== null
        ) {
            return
        }

        generationMutation.mutate(analysis.id)
    }

    function refreshStoredImportance() {

        if (busy) {
            return
        }

        generationMutation.reset()

        void importanceQuery.refetch()
    }

    if (analysis.status !== 'COMPLETED') {
        return null
    }

    if (importanceQuery.isPending) {

        return (

            <LoadingState
                message="Retrieving stored global SHAP explanation..."
            />

        )
    }

    if (importanceQuery.isError && !importanceQuery.data) {

        return (

            <ErrorState
                error={importanceQuery.error}
                onRetry={refreshStoredImportance}
            />

        )
    }

    const result = importanceQuery.data

    // No stored global importance yet.

    if (result === null) {

        return (

            <div className="space-y-6">

                <section className="rounded-xl border border-slate-200 bg-white p-8 shadow-sm">

                    <div className="flex flex-col items-center text-center">

                        <div className="rounded-2xl bg-blue-50 p-5">

                            <Brain className="h-12 w-12 text-blue-600" />

                        </div>

                        <h2 className="mt-5 text-xl font-semibold text-slate-900">

                            Global Explanation Not Yet Generated

                        </h2>

                        <p className="mt-3 max-w-xl text-sm leading-relaxed text-slate-500">

                            Generate SHAP-based global feature
                            importance to understand which software
                            metrics have the greatest influence on
                            the model's predictions across this dataset.

                        </p>

                        <dl className="mt-6 grid w-full max-w-lg grid-cols-2 gap-5 rounded-xl bg-slate-50 p-5">

                            <div>

                                <dt className="text-xs text-slate-500">

                                    Components

                                </dt>

                                <dd className="mt-1 text-xl font-bold text-slate-800">

                                    {analysis.total_components}

                                </dd>

                            </div>

                            <div>

                                <dt className="text-xs text-slate-500">

                                    Model Version

                                </dt>

                                <dd className="mt-1 text-xl font-bold text-slate-800">

                                    {analysis.model_version}

                                </dd>

                            </div>

                        </dl>

                        <button
                            type="button"
                            disabled={
                                busy ||
                                importanceQuery.isFetching
                            }
                            onClick={handleGenerate}
                            className="mt-6 inline-flex items-center gap-3 rounded-lg bg-blue-600 px-6 py-3 text-sm font-semibold text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
                        >

                            {busy ? (

                                <LoaderCircle className="h-5 w-5 animate-spin" />

                            ) : (

                                <Brain className="h-5 w-5" />

                            )}

                            {busy
                                ? 'Generating Global SHAP...'
                                : 'Generate Global SHAP'}

                        </button>

                        <p className="mt-4 max-w-lg text-xs leading-relaxed text-slate-500">

                            Generation requires access to the
                            appropriate ML model and SHAP explainer.
                            Successfully generated results will be
                            stored for future historical access.

                        </p>

                    </div>

                </section>

                {busy && (

                    <section
                        role="status"
                        className="rounded-xl border border-blue-200 bg-blue-50 p-5"
                    >

                        <div className="flex items-start gap-3">

                            <LoaderCircle className="h-6 w-6 shrink-0 animate-spin text-blue-600" />

                            <div>

                                <h3 className="font-semibold text-blue-900">

                                    Computing Global Feature Importance

                                </h3>

                                <p className="mt-2 text-sm leading-relaxed text-blue-800">

                                    Waiting for SHAP computation,
                                    aggregation and database persistence.

                                </p>

                                <p className="mt-2 text-xs text-blue-700">

                                    Keep this page open while the
                                    generation request is pending.

                                </p>

                            </div>

                        </div>

                    </section>

                )}

                {generationMutation.isError && (

                    <div className="space-y-3">

                        <ErrorState error={generationMutation.error} />

                        <p className="rounded-lg bg-amber-50 p-4 text-sm text-amber-800">

                            If generation failed or timed out, check
                            whether the explanation was already
                            stored before attempting another request.

                        </p>

                        <button
                            type="button"
                            onClick={refreshStoredImportance}
                            disabled={importanceQuery.isFetching}
                            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
                        >

                            <RefreshCw className="h-4 w-4" />

                            Check Stored Explanation

                        </button>

                    </div>

                )}

            </div>

        )
    }

    // Validate the historical explanation before
    // rendering any SHAP visualization.

    if (
        !result ||
        !validateGlobalImportance(result, analysis)
    ) {

        return (

            <ErrorState
                error={new Error(

                    'Stored global SHAP results are inconsistent ' +
                    'with the selected historical analysis.',

                )}
                onRetry={refreshStoredImportance}
            />

        )
    }

    // A stored explanation is available.

    const newlyGenerated =
        generationMutation.isSuccess &&
        generationMutation.data.newly_generated

    return (

        <div className="space-y-6">

            <section
                role="status"
                className="rounded-xl border border-emerald-200 bg-emerald-50 p-5"
            >

                <div className="flex flex-wrap items-center justify-between gap-4">

                    <div className="flex items-start gap-3">

                        {newlyGenerated ? (

                            <CheckCircle className="h-6 w-6 shrink-0 text-emerald-600" />

                        ) : (

                            <Database className="h-6 w-6 shrink-0 text-emerald-600" />

                        )}

                        <div>

                            <h2 className="font-semibold text-emerald-900">

                                {newlyGenerated

                                    ? 'Global SHAP Generated Successfully'

                                    : 'Stored Historical Explanation'}

                            </h2>

                            <p className="mt-1 text-sm text-emerald-700">

                                {generationMutation.isSuccess

                                    ? generationMutation.data.message

                                    : 'Displaying persisted global feature importance results.'}

                            </p>

                        </div>

                    </div>

                    <button
                        type="button"
                        disabled={
                            busy ||
                            importanceQuery.isFetching
                        }
                        onClick={refreshStoredImportance}
                        className="inline-flex items-center gap-2 rounded-lg border border-emerald-300 bg-white px-3 py-2 text-sm font-medium text-emerald-700 hover:bg-emerald-100 disabled:opacity-50"
                    >

                        <RefreshCw className={
                            importanceQuery.isFetching
                                ? 'h-4 w-4 animate-spin'
                                : 'h-4 w-4'
                        } />

                        Refresh Stored Results

                    </button>

                </div>

            </section>

            {importanceQuery.isError && (

                <ErrorState
                    error={importanceQuery.error}
                    onRetry={refreshStoredImportance}
                />

            )}

            <GlobalImportanceResults result={result} />

        </div>
    )
}