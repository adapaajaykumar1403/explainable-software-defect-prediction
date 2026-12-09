import {
    Link,
    useParams,
} from 'react-router'

import {
    ArrowLeft,
    Brain,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'

import LoadingState from '../components/common/LoadingState'

import ErrorState from '../components/common/ErrorState'

import EmptyState from '../components/common/EmptyState'

import AnalysisStatus from '../components/analyses/AnalysisStatus'

import GlobalImportancePanel from '../components/explanations/GlobalImportancePanel'

import {
    useAnalysis,
} from '../hooks/useAnalyses'

export default function GlobalImportancePage() {

    const { analysisId: routeId } = useParams()

    const analysisId = Number(routeId)

    const validId =
        Number.isSafeInteger(analysisId) &&
        analysisId > 0

    const analysisQuery = useAnalysis(analysisId)

    if (!validId) {

        return (

            <ErrorState
                error={new Error(
                    'Invalid analysis identifier.',
                )}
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
                title="Global SHAP Explainability"
                description={`${analysis.dataset_name} — ${analysis.model_name} v${analysis.model_version}`}
                actions={
                    <AnalysisStatus status={analysis.status} />
                }
            />

            {analysis.status !== 'COMPLETED' ? (

                <EmptyState
                    title="Global explanation unavailable"
                    description="Global SHAP feature importance can only be generated for completed analyses."
                    icon={Brain}
                    action={

                        <Link
                            to={`/analyses/${analysis.id}`}
                            className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                        >

                            View Analysis Status

                        </Link>

                    }
                />

            ) : (

                <GlobalImportancePanel
                    key={analysis.id}
                    analysis={analysis}
                />

            )}

        </div>
    )
}