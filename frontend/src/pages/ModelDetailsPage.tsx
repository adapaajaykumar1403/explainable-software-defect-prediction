import {
    Link,
    useParams,
} from 'react-router'

import {
    ArrowLeft,
    PlayCircle,
    Brain,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'
import LoadingState from '../components/common/LoadingState'
import ErrorState from '../components/common/ErrorState'

import ModelMetadata from '../components/models/ModelMetadata'

import { useModel } from '../hooks/useModels'

export default function ModelDetailsPage() {

    const { modelId: routeId } = useParams()

    const modelId = Number(routeId)

    const modelQuery = useModel(modelId)

    if (
        !Number.isSafeInteger(modelId) ||
        modelId <= 0
    ) {

        return (
            <ErrorState
                error={new Error('Invalid model identifier.')}
            />
        )
    }

    if (modelQuery.isPending) {

        return (
            <LoadingState message="Loading model information..." />
        )
    }

    if (modelQuery.isError) {

        return (

            <ErrorState
                error={modelQuery.error}
                onRetry={() => {
                    void modelQuery.refetch()
                }}
            />

        )
    }

    const model = modelQuery.data

    return (

        <div>

            <Link
                to="/models"
                className="mb-5 inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-800"
            >

                <ArrowLeft className="h-4 w-4" />

                Back to Model Registry

            </Link>

            <PageHeader
                title={model.model_name}
                description={`Registered model — version ${model.model_version}`}
                actions={

                    model.is_active ? (

                        <Link
                            to={`/analyses/new?modelId=${model.id}`}
                            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-3 text-sm font-medium text-white hover:bg-blue-700"
                        >

                            <PlayCircle className="h-4 w-4" />

                            Use Model

                        </Link>

                    ) : undefined

                }
            />

            <div className="mb-6 flex items-center gap-3 rounded-xl border border-slate-200 bg-white p-5">

                <Brain className="h-8 w-8 text-blue-600" />

                <div>

                    <p className="font-semibold text-slate-800">
                        {model.model_key}
                    </p>

                    <p className="mt-1 text-sm text-slate-500">

                        {model.is_active
                            ? 'Active registered model'
                            : 'Inactive historical model'}

                    </p>

                </div>

            </div>

            <ModelMetadata model={model} />

        </div>
    )
}