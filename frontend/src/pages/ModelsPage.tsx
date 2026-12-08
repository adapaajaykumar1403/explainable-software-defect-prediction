import {
    Brain,
    RefreshCw,
    AlertCircle,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'
import LoadingState from '../components/common/LoadingState'
import ErrorState from '../components/common/ErrorState'
import EmptyState from '../components/common/EmptyState'

import ModelCard from '../components/models/ModelCard'

import {
    useModels,
    useLiveModelInfo,
} from '../hooks/useModels'

export default function ModelsPage() {

    const modelsQuery = useModels()

    const liveQuery = useLiveModelInfo()

    const models = modelsQuery.data ?? []

    const activeCount = models.filter(
        (model) => model.is_active,
    ).length

    return (

        <div>

            <PageHeader
                title="Model Registry"
                description="Explore registered machine learning models, configurations and versioned artifacts."
                actions={

                    <button
                        type="button"
                        disabled={
                            modelsQuery.isFetching ||
                            liveQuery.isFetching
                        }
                        onClick={() => {

                            void modelsQuery.refetch()

                            void liveQuery.refetch()

                        }}
                        className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
                    >

                        <RefreshCw className="h-4 w-4" />

                        Refresh

                    </button>

                }
            />

            {liveQuery.isError && (

                <div
                    role="status"
                    className="mb-6 flex items-start gap-3 rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-700"
                >

                    <AlertCircle className="h-5 w-5 shrink-0" />

                    Live ML model information is unavailable.
                    Historical registry records remain accessible.

                </div>

            )}

            {modelsQuery.isPending ? (

                <LoadingState message="Loading model registry..." />

            ) : modelsQuery.isError ? (

                <ErrorState
                    error={modelsQuery.error}
                    onRetry={() => {
                        void modelsQuery.refetch()
                    }}
                />

            ) : models.length === 0 ? (

                <EmptyState
                    title="No registered models"
                    description="A model must be registered before executing defect predictions."
                    icon={Brain}
                />

            ) : (

                <>

                    <div className="mb-5 flex flex-wrap gap-4 text-sm text-slate-500">

            <span>
              {models.length} registered models
            </span>

                        <span className="font-medium text-emerald-600">
              {activeCount} active
            </span>

                    </div>

                    <div className="grid grid-cols-1 gap-5 xl:grid-cols-2">

                        {models.map((model) => (

                            <ModelCard
                                key={model.id}
                                model={model}
                                liveModel={
                                    liveQuery.isError
                                        ? undefined
                                        : liveQuery.data
                                }
                            />

                        ))}

                    </div>

                </>

            )}

        </div>
    )
}