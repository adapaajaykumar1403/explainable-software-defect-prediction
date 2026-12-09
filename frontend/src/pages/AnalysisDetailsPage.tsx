import {
    Link,
    useParams,
} from 'react-router'

import {
    ArrowLeft,
    AlertCircle,
    Database,
    Brain,
    Clock,
    ListOrdered,
    BrainCircuit,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'
import LoadingState from '../components/common/LoadingState'
import ErrorState from '../components/common/ErrorState'

import AnalysisStatus from '../components/analyses/AnalysisStatus'
import AnalysisSummary from '../components/analyses/AnalysisSummary'
import AnalysisProgress from '../components/analyses/AnalysisProgress'

import AnalysisResults from '../components/analyses/AnalysisResults'
import { useDataset } from '../hooks/useDatasets'

import {
    useAnalysis,
} from '../hooks/useAnalyses'

import {
    formatDate,
    formatPercentage,
} from '../utils/format'

export default function AnalysisDetailsPage() {

    const { analysisId: routeId } = useParams()

    const analysisId = Number(routeId)

    const analysisQuery = useAnalysis(analysisId)

    const datasetQuery = useDataset(
        analysisQuery.data?.dataset_id ?? 0,
    )

    if (
        !Number.isSafeInteger(analysisId) ||
        analysisId <= 0
    ) {

        return (

            <ErrorState
                error={new Error('Invalid analysis identifier.')}
            />

        )
    }

    if (analysisQuery.isPending) {

        return (

            <LoadingState message="Loading analysis results..." />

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

    const historyUrl = datasetQuery.data

        ? `/analyses?projectId=${datasetQuery.data.project_id}&datasetId=${analysis.dataset_id}`

        : '/analyses'

    const metadata = [

        {
            label: 'Analysis ID',
            value: analysis.id,
        },

        {
            label: 'Dataset ID',
            value: analysis.dataset_id,
        },

        {
            label: 'Model ID',
            value: analysis.model_id,
        },

        {
            label: 'Model Version',
            value: analysis.model_version,
        },

        {
            label: 'Classification Threshold',
            value: formatPercentage(
                analysis.classification_threshold,
            ),
        },

        {
            label: 'Started At',
            value: formatDate(analysis.started_at),
        },

        {
            label: 'Completed At',
            value: formatDate(analysis.completed_at),
        },

        {
            label: 'Execution Time',
            value:
                analysis.execution_time_ms === null
                    ? '—'
                    : `${analysis.execution_time_ms} ms`,
        },
    ]

    return (

        <div className="space-y-6">

            <Link
                to={historyUrl}
                className="inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-800"
            >

                <ArrowLeft className="h-4 w-4" />

                Back to Analysis History

            </Link>

            <PageHeader
                title={`Analysis #${analysis.id}`}
                description={`${analysis.dataset_name} — ${analysis.model_name} v${analysis.model_version}`}
                actions={

                    <div className="flex flex-wrap items-center gap-3">

                        <AnalysisStatus status={analysis.status} />

                        {analysis.status === 'COMPLETED' && (

                            <>

                                <Link
                                    to={`/analyses/${analysis.id}/rankings`}
                                    className="inline-flex items-center gap-2 rounded-lg border border-blue-200 bg-white px-4 py-2.5 text-sm font-medium text-blue-600 hover:bg-blue-50"
                                >

                                    <ListOrdered className="h-4 w-4" />

                                    Risk Prioritization

                                </Link>

                                <Link
                                    to={`/analyses/${analysis.id}/global-importance`}
                                    className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                                >

                                    <BrainCircuit className="h-4 w-4" />

                                    Global SHAP

                                </Link>

                            </>

                        )}

                    </div>

                }
            />

            {/* Analysis summary */}

            <AnalysisSummary analysis={analysis} />

            {/* Running analysis */}

            {analysis.status === 'RUNNING' && (

                <AnalysisProgress />

            )}

            {/* Failed analysis */}

            {analysis.status === 'FAILED' && (

                <section
                    role="alert"
                    className="rounded-xl border border-red-200 bg-red-50 p-6"
                >

                    <div className="flex items-start gap-3">

                        <AlertCircle className="h-6 w-6 shrink-0 text-red-600" />

                        <div>

                            <h2 className="font-semibold text-red-800">
                                Analysis Execution Failed
                            </h2>

                            <p className="mt-2 text-sm text-red-700">

                                {analysis.failure_reason ??
                                    'No failure reason was provided.'}

                            </p>

                            <p className="mt-3 text-sm text-red-700">

                                The historical analysis record has
                                been preserved. Prediction results
                                are not available for this failed run.

                            </p>

                        </div>

                    </div>

                </section>

            )}

            {/* Completed analysis */}

            {analysis.status === 'COMPLETED' && (

                <section className="rounded-xl border border-emerald-200 bg-emerald-50 p-5">

                    <h2 className="font-semibold text-emerald-800">
                        Analysis Completed Successfully
                    </h2>

                    <p className="mt-2 text-sm text-emerald-700">

                        The defect predictions and risk rankings
                        have been persisted successfully.

                    </p>

                    <p className="mt-2 text-sm text-emerald-700">

                        Explore the historical prediction distribution,
                        evaluation metrics and individual component
                        predictions below.

                    </p>

                </section>

            )}
            {analysis.status === 'COMPLETED' && (

                <AnalysisResults analysis={analysis} />

            )}

            {/* Historical metadata */}

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <div className="mb-5 flex items-center gap-3">

                    <Clock className="h-5 w-5 text-blue-600" />

                    <h2 className="text-lg font-semibold text-slate-900">
                        Analysis Metadata
                    </h2>

                </div>

                <dl className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-3">

                    {metadata.map((item) => (

                        <div key={item.label}>

                            <dt className="text-sm text-slate-500">
                                {item.label}
                            </dt>

                            <dd className="mt-1 break-words text-sm font-semibold text-slate-800">
                                {item.value}
                            </dd>

                        </div>

                    ))}

                </dl>

            </section>

            {/* Related entities */}

            <div className="grid grid-cols-1 gap-5 md:grid-cols-2">

                <Link
                    to={`/datasets/${analysis.dataset_id}`}
                    className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-5 hover:border-blue-300"
                >

                    <Database className="h-8 w-8 shrink-0 text-violet-600" />

                    <div className="min-w-0">

                        <p className="font-semibold text-slate-800">
                            View Source Dataset
                        </p>

                        <p className="mt-1 break-words text-sm text-slate-500">
                            {analysis.dataset_name}
                        </p>

                    </div>

                </Link>

                <Link
                    to={`/models/${analysis.model_id}`}
                    className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-5 hover:border-blue-300"
                >

                    <Brain className="h-8 w-8 shrink-0 text-blue-600" />

                    <div className="min-w-0">

                        <p className="font-semibold text-slate-800">
                            View Historical Model
                        </p>

                        <p className="mt-1 break-words text-sm text-slate-500">

                            {analysis.model_name}
                            {' v'}
                            {analysis.model_version}

                        </p>

                    </div>

                </Link>

            </div>

        </div>
    )
}