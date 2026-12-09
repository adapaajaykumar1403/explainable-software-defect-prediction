import {
    Link,
    useParams,
} from 'react-router'

import {
    ArrowLeft,
    Target,
    BrainCircuit,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'

import LoadingState from '../components/common/LoadingState'

import ErrorState from '../components/common/ErrorState'

import EmptyState from '../components/common/EmptyState'

import AnalysisStatus from '../components/analyses/AnalysisStatus'

import PrioritizationDashboard from '../components/prioritization/PrioritizationDashboard'

import {
    useAnalysis,
    useAnalysisRankings,
} from '../hooks/useAnalyses'

import {
    validateRankings,
} from '../utils/prioritization'

import {
    formatPercentage,
} from '../utils/format'

export default function RiskRankingPage() {

    const { analysisId: routeId } = useParams()

    const analysisId = Number(routeId)

    const validId =
        Number.isSafeInteger(analysisId) &&
        analysisId > 0

    const analysisQuery = useAnalysis(analysisId)

    const completed =
        validId &&
        analysisQuery.isSuccess &&
        analysisQuery.data.status === 'COMPLETED'

    const rankingsQuery = useAnalysisRankings(
        analysisId,
        completed,
    )

    if (!validId) {

        return (

            <ErrorState
                error={new Error('Invalid analysis identifier.')}
            />

        )
    }

    if (analysisQuery.isPending) {

        return (

            <LoadingState
                message="Loading historical analysis..."
            />

        )
    }

    if (analysisQuery.isError) {

        return (

            <ErrorState
                error={analysisQuery.error}
                onRetry={() => {
                    void analysisQuery.refetch()
                }}
            />

        )
    }

    const analysis = analysisQuery.data

    return (

        <div className="space-y-6">

            <Link
                to={`/analyses/${analysis.id}`}
                className="inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-800"
            >

                <ArrowLeft className="h-4 w-4" />

                Back to Analysis #{analysis.id}

            </Link>

            <PageHeader
                title="Defect Risk Prioritization"
                description={`${analysis.dataset_name} — ${analysis.model_name} v${analysis.model_version}`}
                actions={

                    <div className="flex flex-wrap items-center gap-3">

                        <AnalysisStatus status={analysis.status} />

                        {analysis.status === 'COMPLETED' && (

                            <Link
                                to={`/analyses/${analysis.id}/global-importance`}
                                className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                            >

                                <BrainCircuit className="h-4 w-4" />

                                Global SHAP

                            </Link>

                        )}

                    </div>

                }
            />

            <section className="rounded-xl border border-slate-200 bg-white p-5">

                <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">

                    <div>

                        <p className="text-xs text-slate-500">
                            Historical Analysis
                        </p>

                        <p className="mt-1 font-semibold text-slate-800">
                            #{analysis.id}
                        </p>

                    </div>

                    <div>

                        <p className="text-xs text-slate-500">
                            Total Components
                        </p>

                        <p className="mt-1 font-semibold text-slate-800">
                            {analysis.total_components}
                        </p>

                    </div>

                    <div>

                        <p className="text-xs text-slate-500">
                            Model Version
                        </p>

                        <p className="mt-1 font-semibold text-slate-800">
                            {analysis.model_version}
                        </p>

                    </div>

                    <div>

                        <p className="text-xs text-slate-500">
                            Classification Threshold
                        </p>

                        <p className="mt-1 font-semibold text-slate-800">

                            {formatPercentage(
                                analysis.classification_threshold,
                            )}

                        </p>

                    </div>

                </div>

            </section>

            {analysis.status !== 'COMPLETED' ? (

                <EmptyState
                    title="Risk rankings unavailable"
                    description="Prioritization results are available only for completed analyses."
                    icon={Target}
                    action={

                        <Link
                            to={`/analyses/${analysis.id}`}
                            className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                        >

                            View Analysis Status

                        </Link>

                    }
                />

            ) : rankingsQuery.isPending ? (

                <LoadingState
                    message="Loading persistent risk rankings..."
                />

            ) : rankingsQuery.isError ? (

                <ErrorState
                    error={rankingsQuery.error}
                    onRetry={() => {
                        void rankingsQuery.refetch()
                    }}
                />

            ) : !validateRankings(
                rankingsQuery.data,
                analysis,
            ) ? (

                <ErrorState
                    error={new Error(
                        'Stored risk rankings are inconsistent with the historical analysis.',
                    )}
                    onRetry={() => {
                        void rankingsQuery.refetch()
                    }}
                />

            ) : (

                <PrioritizationDashboard
                    key={analysis.id}
                    analysis={analysis}
                    rankings={rankingsQuery.data}
                />

            )}

        </div>
    )
}