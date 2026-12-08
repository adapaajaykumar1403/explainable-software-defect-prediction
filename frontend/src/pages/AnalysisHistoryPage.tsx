import { useState } from 'react'

import {
    Link,
    useSearchParams,
} from 'react-router'

import {
    History,
    CheckCircle,
    XCircle,
    Activity,
    PlayCircle,
    FolderOpen,
    Database,
    Search,
    RefreshCw,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'
import StatCard from '../components/common/StatCard'
import LoadingState from '../components/common/LoadingState'
import ErrorState from '../components/common/ErrorState'
import EmptyState from '../components/common/EmptyState'

import AnalysisHistoryTable from '../components/analyses/AnalysisHistoryTable'

import { useProjects } from '../hooks/useProjects'

import {
    useProjectDatasets,
} from '../hooks/useDatasets'

import {
    useDatasetAnalyses,
} from '../hooks/useAnalyses'

import type {
    AnalysisStatus,
} from '../types/analysis'

type StatusFilter = 'all' | AnalysisStatus

export default function AnalysisHistoryPage() {

    const [searchParams, setSearchParams] =
        useSearchParams()

    const [search, setSearch] = useState('')

    const [statusFilter, setStatusFilter] =
        useState<StatusFilter>('all')

    const requestedProjectId = Number(
        searchParams.get('projectId'),
    )

    const requestedDatasetId = Number(
        searchParams.get('datasetId'),
    )

    const projectsQuery = useProjects()

    const projects = projectsQuery.data ?? []

    const selectedProject = projects.find(
        (project) => project.id === requestedProjectId,
    )

    const datasetsQuery = useProjectDatasets(
        selectedProject?.id ?? 0,
    )

    const datasets = datasetsQuery.data ?? []

    const selectedDataset = datasets.find(
        (dataset) =>
            dataset.id === requestedDatasetId &&
            dataset.project_id === selectedProject?.id,
    )

    const historyQuery = useDatasetAnalyses(
        selectedDataset?.id ?? 0,
    )

    const analyses = historyQuery.data ?? []

    // Statistics for the selected dataset.

    const completedCount = analyses.filter(
        (analysis) => analysis.status === 'COMPLETED',
    ).length

    const failedCount = analyses.filter(
        (analysis) => analysis.status === 'FAILED',
    ).length

    const runningCount = analyses.filter(
        (analysis) => analysis.status === 'RUNNING',
    ).length

    // History filtering.

    const searchTerm = search.trim().toLowerCase()

    const filtered = analyses.filter((analysis) => {

        const matchesStatus =
            statusFilter === 'all' ||
            analysis.status === statusFilter

        const matchesSearch = [

            String(analysis.id),

            `#${analysis.id}`,

            analysis.dataset_name,

            analysis.model_name,

            analysis.model_version,

            analysis.failure_reason ?? '',

        ].some((value) =>
            value.toLowerCase().includes(searchTerm),
        )

        return matchesStatus && matchesSearch
    })

    function selectProject(value: string) {

        const params = new URLSearchParams(searchParams)

        if (value) {
            params.set('projectId', value)
        } else {
            params.delete('projectId')
        }

        params.delete('datasetId')

        setSearch('')

        setStatusFilter('all')

        setSearchParams(params)
    }

    function selectDataset(value: string) {

        const params = new URLSearchParams(searchParams)

        if (value) {
            params.set('datasetId', value)
        } else {
            params.delete('datasetId')
        }

        setSearch('')

        setStatusFilter('all')

        setSearchParams(params)
    }

    return (
        <div>

            <PageHeader
                title="Analysis History"
                description="Explore historical defect predictions, execution outcomes and model configurations."
                actions={
                    <Link
                        to="/analyses/new"
                        className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                    >
                        <PlayCircle className="h-4 w-4" />
                        New Analysis
                    </Link>
                }
            />

            {projectsQuery.isPending ? (

                <LoadingState message="Loading projects..." />

            ) : projectsQuery.isError ? (

                <ErrorState
                    error={projectsQuery.error}
                    onRetry={() => {
                        void projectsQuery.refetch()
                    }}
                />

            ) : projects.length === 0 ? (

                <EmptyState
                    title="No software projects"
                    description="Create a project and upload a dataset before executing an analysis."
                    icon={FolderOpen}
                />

            ) : (

                <div className="space-y-6">

                    {/* Project and dataset selection */}

                    <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

                        <div className="grid grid-cols-1 gap-5 md:grid-cols-2">

                            <div>

                                <label
                                    htmlFor="history-project"
                                    className="mb-2 block text-sm font-medium text-slate-700"
                                >
                                    Software Project
                                </label>

                                <select
                                    id="history-project"
                                    value={selectedProject?.id ?? ''}
                                    onChange={(event) =>
                                        selectProject(event.target.value)
                                    }
                                    className="w-full rounded-lg border border-slate-300 bg-white px-4 py-3 text-sm outline-none focus:border-blue-500"
                                >

                                    <option value="">
                                        Select project
                                    </option>

                                    {projects.map((project) => (
                                        <option
                                            key={project.id}
                                            value={project.id}
                                        >
                                            {project.project_name}
                                        </option>
                                    ))}

                                </select>

                            </div>

                            <div>

                                <label
                                    htmlFor="history-dataset"
                                    className="mb-2 block text-sm font-medium text-slate-700"
                                >
                                    Dataset
                                </label>

                                <select
                                    id="history-dataset"
                                    value={selectedDataset?.id ?? ''}
                                    disabled={
                                        !selectedProject ||
                                        datasetsQuery.isPending ||
                                        datasetsQuery.isError
                                    }
                                    onChange={(event) =>
                                        selectDataset(event.target.value)
                                    }
                                    className="w-full rounded-lg border border-slate-300 bg-white px-4 py-3 text-sm outline-none focus:border-blue-500 disabled:bg-slate-100"
                                >

                                    <option value="">
                                        Select dataset
                                    </option>

                                    {datasets.map((dataset) => (

                                        <option
                                            key={dataset.id}
                                            value={dataset.id}
                                        >
                                            {dataset.dataset_name}
                                        </option>

                                    ))}

                                </select>

                            </div>

                        </div>

                        {selectedProject &&
                            datasetsQuery.isPending && (

                                <p className="mt-3 text-sm text-slate-500">
                                    Loading project datasets...
                                </p>

                            )}

                        {selectedProject &&
                            datasetsQuery.isError && (

                                <div className="mt-4">

                                    <ErrorState
                                        error={datasetsQuery.error}
                                        onRetry={() => {
                                            void datasetsQuery.refetch()
                                        }}
                                    />

                                </div>

                            )}

                    </section>

                    {/* Empty selection */}

                    {!selectedProject ? (

                        <EmptyState
                            title="Select a software project"
                            description="Choose a project to explore its dataset analysis history."
                            icon={FolderOpen}
                        />

                    ) : datasetsQuery.isPending ||
                    datasetsQuery.isError ? null

                        : datasets.length === 0 ? (

                            <EmptyState
                                title="No stored datasets"
                                description="Upload a software metrics dataset to this project first."
                                icon={Database}
                            />

                        ) : !selectedDataset ? (

                            <EmptyState
                                title="Select a dataset"
                                description="Choose a dataset to retrieve its historical analyses."
                                icon={History}
                            />

                        ) : historyQuery.isPending ? (

                            <LoadingState message="Loading analysis history..." />

                        ) : historyQuery.isError ? (

                            <ErrorState
                                error={historyQuery.error}
                                onRetry={() => {
                                    void historyQuery.refetch()
                                }}
                            />

                        ) : (

                            <>

                                {/* Dataset history statistics */}

                                <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">

                                    <StatCard
                                        title="Total Analyses"
                                        value={analyses.length}
                                        icon={History}
                                        color="blue"
                                    />

                                    <StatCard
                                        title="Completed"
                                        value={completedCount}
                                        icon={CheckCircle}
                                        color="emerald"
                                    />

                                    <StatCard
                                        title="Failed"
                                        value={failedCount}
                                        icon={XCircle}
                                        color="red"
                                    />

                                    <StatCard
                                        title="Running"
                                        value={runningCount}
                                        icon={Activity}
                                        color="amber"
                                    />

                                </div>

                                {/* History filters */}

                                <section className="rounded-xl border border-slate-200 bg-white p-5">

                                    <div className="flex flex-wrap items-center gap-3">

                                        <div className="relative min-w-48 flex-1">

                                            <Search className="absolute left-3 top-3 h-4 w-4 text-slate-400" />

                                            <input
                                                type="search"
                                                aria-label="Search analysis history"
                                                value={search}
                                                onChange={(event) =>
                                                    setSearch(event.target.value)
                                                }
                                                placeholder="Search analysis ID or model..."
                                                className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-4 text-sm outline-none focus:border-blue-500"
                                            />

                                        </div>

                                        <select
                                            aria-label="Filter analysis status"
                                            value={statusFilter}
                                            onChange={(event) =>
                                                setStatusFilter(
                                                    event.target.value as StatusFilter,
                                                )
                                            }
                                            className="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm"
                                        >
                                            <option value="all">All statuses</option>
                                            <option value="COMPLETED">Completed</option>
                                            <option value="FAILED">Failed</option>
                                            <option value="RUNNING">Running</option>
                                        </select>

                                        <button
                                            type="button"
                                            disabled={historyQuery.isFetching}
                                            onClick={() => {
                                                void historyQuery.refetch()
                                            }}
                                            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 px-4 py-2.5 text-sm text-slate-600 hover:bg-slate-50 disabled:opacity-50"
                                        >

                                            <RefreshCw
                                                className={
                                                    historyQuery.isFetching
                                                        ? 'h-4 w-4 animate-spin'
                                                        : 'h-4 w-4'
                                                }
                                            />

                                            Refresh

                                        </button>

                                    </div>

                                    <p className="mt-4 text-sm text-slate-500">

                                        Showing {filtered.length} of {analyses.length}
                                        {' '}analyses for {selectedDataset.dataset_name}.

                                    </p>

                                </section>

                                <AnalysisHistoryTable
                                    analyses={filtered}
                                />

                            </>

                        )}

                </div>

            )}

        </div>
    )
}