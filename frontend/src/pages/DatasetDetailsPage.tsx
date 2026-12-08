import {
    Link,
    useParams,
} from 'react-router'

import {
    ArrowLeft,
    Layers,
    Bug,
    ShieldCheck,
    ChartBar,
    PlayCircle,
    History,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'

import LoadingState from '../components/common/LoadingState'

import ErrorState from '../components/common/ErrorState'

import StatCard from '../components/common/StatCard'

import ComponentTable from '../components/datasets/ComponentTable'

import {
    useDataset,
    useDatasetComponents,
} from '../hooks/useDatasets'

import { formatDate } from '../utils/format'

import { METRIC_FEATURES } from '../types/metrics'

export default function DatasetDetailsPage() {

    const { datasetId: routeId } = useParams()

    const datasetId = Number(routeId)

    const validId =
        Number.isSafeInteger(datasetId) &&
        datasetId > 0

    const datasetQuery = useDataset(datasetId)

    const componentsQuery = useDatasetComponents(datasetId)

    if (!validId) {

        return (

            <ErrorState
                error={new Error('Invalid dataset identifier.')}
            />

        )
    }

    if (datasetQuery.isPending) {

        return (
            <LoadingState message="Loading dataset information..." />
        )
    }

    if (datasetQuery.isError) {

        return (

            <ErrorState
                error={datasetQuery.error}
                onRetry={() => {
                    void datasetQuery.refetch()
                }}
            />

        )
    }

    const dataset = datasetQuery.data

    const metadata = [
        {
            label: 'Dataset ID',
            value: dataset.id,
        },
        {
            label: 'Project ID',
            value: dataset.project_id,
        },
        {
            label: 'Project Version',
            value: dataset.project_version,
        },
        {
            label: 'Source Type',
            value: dataset.source_type,
        },
        {
            label: 'Source Filename',
            value: dataset.source_filename,
        },
        {
            label: 'Metric Schema',
            value: dataset.metric_schema_version,
        },
        {
            label: 'Created At',
            value: formatDate(dataset.created_at),
        },
        {
            label: 'Ground-truth Labels',
            value: dataset.actual_labels_available
                ? 'Available'
                : 'Not available',
        },
    ]

    return (

        <div>

            <Link
                to={`/datasets?projectId=${dataset.project_id}`}
                className="mb-5 inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-800"
            >

                <ArrowLeft className="h-4 w-4" />

                Back to Datasets

            </Link>

            <PageHeader
                title={dataset.dataset_name}
                description={`Software metrics dataset — version ${dataset.project_version}`}
                actions={
                    <div className="flex flex-wrap items-center gap-3">

                        <Link
                            to={`/analyses?projectId=${dataset.project_id}&datasetId=${dataset.id}`}
                            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-3 text-sm font-medium text-slate-700 hover:bg-slate-50"
                        >

                            <History className="h-4 w-4" />

                            View History

                        </Link>

                        <Link
                            to={`/analyses/new?projectId=${dataset.project_id}&datasetId=${dataset.id}`}
                            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-3 text-sm font-medium text-white hover:bg-blue-700"
                        >

                            <PlayCircle className="h-4 w-4" />

                            Run Analysis

                        </Link>

                    </div>
                }
            />

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">

                <StatCard
                    title="Total Components"
                    value={dataset.total_components}
                    icon={Layers}
                    color="blue"
                />

                <StatCard
                    title="Software Metrics"
                    value={METRIC_FEATURES.length}
                    icon={ChartBar}
                    color="violet"
                />

                <StatCard
                    title="Actual Defective"
                    value={dataset.actual_defective ?? 'Unknown'}
                    icon={Bug}
                    color="red"
                />

                <StatCard
                    title="Actual Non-defective"
                    value={dataset.actual_non_defective ?? 'Unknown'}
                    icon={ShieldCheck}
                    color="emerald"
                />

            </div>

            <section className="my-6 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <h2 className="mb-5 text-lg font-semibold text-slate-900">
                    Dataset Metadata
                </h2>

                <dl className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-3">

                    {metadata.map((item) => (

                        <div key={item.label}>

                            <dt className="text-sm text-slate-500">

                                {item.label}

                            </dt>

                            <dd className="mt-1 break-all text-sm font-medium text-slate-800">

                                {item.value}

                            </dd>

                        </div>

                    ))}

                </dl>

                <div className="mt-6 border-t border-slate-100 pt-5">

                    <p className="text-sm text-slate-500">

                        Dataset SHA-256 Fingerprint

                    </p>

                    <p className="mt-2 break-all rounded-lg bg-slate-50 p-3 font-mono text-xs text-slate-700">

                        {dataset.content_sha256}

                    </p>

                </div>

            </section>

            {componentsQuery.isPending ? (

                <LoadingState message="Loading stored software components..." />

            ) : componentsQuery.isError ? (

                <ErrorState
                    error={componentsQuery.error}
                    onRetry={() => {
                        void componentsQuery.refetch()
                    }}
                />

            ) : (

                <ComponentTable
                    key={datasetId}
                    components={componentsQuery.data}
                />

            )}

        </div>
    )
}
