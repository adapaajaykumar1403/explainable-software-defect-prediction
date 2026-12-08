import {
    Link,
    useNavigate,
    useSearchParams,
} from 'react-router'

import {
    FolderOpen,
    Database,
    Brain,
    PlayCircle,
    CheckCircle,
    AlertCircle,
    History,
} from 'lucide-react'

import ErrorState from '../common/ErrorState'
import LoadingState from '../common/LoadingState'

import AnalysisProgress from './AnalysisProgress'
import AnalysisStatus from './AnalysisStatus'

import { useProjects } from '../../hooks/useProjects'

import {
    useProjectDatasets,
} from '../../hooks/useDatasets'

import {
    useModels,
    useLiveModelInfo,
} from '../../hooks/useModels'

import {
    useExecuteAnalysis,
    useDatasetAnalyses,
} from '../../hooks/useAnalyses'

import {
    isModelCompatible,
    sameModelIdentity,
} from '../../utils/model'

import {
    formatDate,
    formatPercentage,
} from '../../utils/format'

export default function AnalysisForm() {

    const navigate = useNavigate()

    const [searchParams, setSearchParams] =
        useSearchParams()

    const projectId = Number(
        searchParams.get('projectId'),
    )

    const requestedDatasetId = Number(
        searchParams.get('datasetId'),
    )

    const requestedModelId = Number(
        searchParams.get('modelId'),
    )

    // Retrieve backend records.

    const projectsQuery = useProjects()

    const modelsQuery = useModels()

    const liveModelQuery = useLiveModelInfo()

    const projects = projectsQuery.data ?? []

    const models = modelsQuery.data ?? []

    // Resolve the selected project.

    const selectedProject = projects.find(
        (project) => project.id === projectId,
    )

    const datasetsQuery = useProjectDatasets(
        selectedProject?.id ?? 0,
    )

    const datasets = datasetsQuery.data ?? []

    // Resolve the selected dataset.
    // The dataset must belong to the selected project.

    const selectedDataset = datasets.find(
        (dataset) =>
            dataset.id === requestedDatasetId &&
            dataset.project_id === selectedProject?.id,
    )

    // Resolve the selected model.

    const selectedModel = models.find(
        (model) => model.id === requestedModelId,
    )

    // Retrieve previous analyses for the selected dataset.

    const historyQuery = useDatasetAnalyses(
        selectedDataset?.id ?? 0,
    )

    const executeMutation = useExecuteAnalysis()

    const busy = executeMutation.isPending

    // Frontend schema compatibility check.

    const compatible =
        selectedModel !== undefined &&
        selectedDataset !== undefined &&
        isModelCompatible(
            selectedModel,
            selectedDataset,
        )

    // Live model identity check.

    const liveIdentityMatches =
        selectedModel !== undefined &&
        !liveModelQuery.isError &&
        liveModelQuery.data !== undefined &&
        sameModelIdentity(
            selectedModel,
            liveModelQuery.data,
        )

    const canExecute =

        selectedProject !== undefined &&

        selectedDataset !== undefined &&

        selectedModel !== undefined &&

        !projectsQuery.isError &&

        !datasetsQuery.isError &&

        !modelsQuery.isError &&

        compatible &&

        liveIdentityMatches &&

        !busy

    // Selection handlers.

    function selectProject(value: string) {

        if (busy) {
            return
        }

        executeMutation.reset()

        const params = new URLSearchParams(searchParams)

        if (value) {

            params.set('projectId', value)

        } else {

            params.delete('projectId')
        }

        // A different project requires a new dataset.

        params.delete('datasetId')

        setSearchParams(params)
    }

    function selectDataset(value: string) {

        if (busy) {
            return
        }

        executeMutation.reset()

        const params = new URLSearchParams(searchParams)

        if (value) {

            params.set('datasetId', value)

        } else {

            params.delete('datasetId')
        }

        setSearchParams(params)
    }

    function selectModel(value: string) {

        if (busy) {
            return
        }

        executeMutation.reset()

        const params = new URLSearchParams(searchParams)

        if (value) {

            params.set('modelId', value)

        } else {

            params.delete('modelId')
        }

        setSearchParams(params)
    }

    // Execute the analysis.

    function handleExecute() {

        if (
            !canExecute ||
            !selectedDataset ||
            !selectedModel
        ) {
            return
        }

        executeMutation.mutate({

            datasetId: selectedDataset.id,

            modelId: selectedModel.id,

        }, {

            onSuccess: (analysis) => {

                navigate(
                    `/analyses/${analysis.id}`,
                )
            },
        })
    }

    // Initial data loading.

    if (
        projectsQuery.isPending ||
        modelsQuery.isPending
    ) {

        return (
            <LoadingState message="Loading analysis configuration..." />
        )
    }

    if (projectsQuery.isError) {

        return (

            <ErrorState
                error={projectsQuery.error}
                onRetry={() => {
                    void projectsQuery.refetch()
                }}
            />

        )
    }

    if (modelsQuery.isError) {

        return (

            <ErrorState
                error={modelsQuery.error}
                onRetry={() => {
                    void modelsQuery.refetch()
                }}
            />

        )
    }

    return (

        <div className="space-y-6">

            {/* =====================================
          STEP 1: SELECT SOFTWARE PROJECT
          ===================================== */}

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <div className="mb-5 flex items-center gap-3">

                    <FolderOpen className="h-6 w-6 text-blue-600" />

                    <h2 className="text-lg font-semibold text-slate-900">
                        1. Select Software Project
                    </h2>

                </div>

                <label
                    htmlFor="analysis-project"
                    className="mb-2 block text-sm font-medium text-slate-700"
                >

                    Software Project

                </label>

                <select
                    id="analysis-project"
                    value={selectedProject?.id ?? ''}
                    disabled={busy}
                    onChange={(event) =>
                        selectProject(event.target.value)
                    }
                    className="w-full rounded-lg border border-slate-300 bg-white px-4 py-3 text-sm outline-none focus:border-blue-500 disabled:bg-slate-100"
                >

                    <option value="">
                        Select a software project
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

                {projects.length === 0 && (

                    <p className="mt-3 text-sm text-slate-500">

                        No projects are available.{' '}

                        <Link
                            to="/projects"
                            className="font-medium text-blue-600"
                        >

                            Create a project first.

                        </Link>

                    </p>

                )}

            </section>

            {/* =====================================
          STEP 2: SELECT DATASET
          ===================================== */}

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <div className="mb-5 flex items-center gap-3">

                    <Database className="h-6 w-6 text-violet-600" />

                    <h2 className="text-lg font-semibold text-slate-900">
                        2. Select Dataset
                    </h2>

                </div>

                {!selectedProject ? (

                    <p className="text-sm text-slate-500">
                        Select a software project first.
                    </p>

                ) : datasetsQuery.isPending ? (

                    <LoadingState message="Loading project datasets..." />

                ) : datasetsQuery.isError ? (

                    <ErrorState
                        error={datasetsQuery.error}
                        onRetry={() => {
                            void datasetsQuery.refetch()
                        }}
                    />

                ) : datasets.length === 0 ? (

                    <p className="text-sm text-slate-500">

                        This project has no stored datasets.{' '}

                        <Link
                            to={`/datasets?projectId=${selectedProject.id}`}
                            className="font-medium text-blue-600"
                        >

                            Upload a dataset.

                        </Link>

                    </p>

                ) : (

                    <>

                        <label
                            htmlFor="analysis-dataset"
                            className="mb-2 block text-sm font-medium text-slate-700"
                        >

                            Software Metrics Dataset

                        </label>

                        <select
                            id="analysis-dataset"
                            value={selectedDataset?.id ?? ''}
                            disabled={busy}
                            onChange={(event) =>
                                selectDataset(event.target.value)
                            }
                            className="w-full rounded-lg border border-slate-300 bg-white px-4 py-3 text-sm outline-none focus:border-blue-500 disabled:bg-slate-100"
                        >

                            <option value="">
                                Select a stored dataset
                            </option>

                            {datasets.map((dataset) => (

                                <option
                                    key={dataset.id}
                                    value={dataset.id}
                                >

                                    {dataset.dataset_name}
                                    {' — '}
                                    {dataset.total_components} components

                                </option>

                            ))}

                        </select>

                    </>

                )}

                {selectedDataset && (

                    <dl className="mt-5 grid grid-cols-1 gap-5 rounded-lg bg-slate-50 p-5 sm:grid-cols-2">

                        <div>

                            <dt className="text-xs text-slate-500">
                                Total Components
                            </dt>

                            <dd className="mt-1 font-semibold text-slate-800">
                                {selectedDataset.total_components}
                            </dd>

                        </div>

                        <div>

                            <dt className="text-xs text-slate-500">
                                Project Version
                            </dt>

                            <dd className="mt-1 font-semibold text-slate-800">
                                {selectedDataset.project_version}
                            </dd>

                        </div>

                        <div>

                            <dt className="text-xs text-slate-500">
                                Metric Schema
                            </dt>

                            <dd className="mt-1 break-words text-sm font-semibold text-slate-800">
                                {selectedDataset.metric_schema_version}
                            </dd>

                        </div>

                        <div>

                            <dt className="text-xs text-slate-500">
                                Actual Defect Labels
                            </dt>

                            <dd className="mt-1 text-sm font-semibold text-slate-800">

                                {selectedDataset.actual_labels_available
                                    ? 'Available'
                                    : 'Not available'}

                            </dd>

                        </div>

                        <div>

                            <dt className="text-xs text-slate-500">
                                Actual Defective
                            </dt>

                            <dd className="mt-1 font-semibold text-red-600">

                                {selectedDataset.actual_defective ?? 'Unknown'}

                            </dd>

                        </div>

                        <div>

                            <dt className="text-xs text-slate-500">
                                Actual Non-defective
                            </dt>

                            <dd className="mt-1 font-semibold text-emerald-600">

                                {selectedDataset.actual_non_defective ?? 'Unknown'}

                            </dd>

                        </div>

                    </dl>

                )}

            </section>

            {/* =====================================
          STEP 3: SELECT MACHINE LEARNING MODEL
          ===================================== */}

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <div className="mb-5 flex items-center gap-3">

                    <Brain className="h-6 w-6 text-emerald-600" />

                    <h2 className="text-lg font-semibold text-slate-900">
                        3. Select Machine Learning Model
                    </h2>

                </div>

                <label
                    htmlFor="analysis-model"
                    className="mb-2 block text-sm font-medium text-slate-700"
                >

                    Registered Model

                </label>

                <select
                    id="analysis-model"
                    value={selectedModel?.id ?? ''}
                    disabled={busy}
                    onChange={(event) =>
                        selectModel(event.target.value)
                    }
                    className="w-full rounded-lg border border-slate-300 bg-white px-4 py-3 text-sm outline-none focus:border-blue-500 disabled:bg-slate-100"
                >

                    <option value="">
                        Select a machine learning model
                    </option>

                    {models.map((model) => {

                        const unsupported =
                            selectedDataset !== undefined &&
                            !isModelCompatible(
                                model,
                                selectedDataset,
                            )

                        return (

                            <option
                                key={model.id}
                                value={model.id}
                                disabled={
                                    !model.is_active ||
                                    unsupported
                                }
                            >

                                {model.model_name}
                                {' — v'}
                                {model.model_version}

                                {!model.is_active
                                    ? ' (Inactive)'
                                    : unsupported
                                        ? ' (Incompatible)'
                                        : ''}

                            </option>

                        )
                    })}

                </select>

                {models.length === 0 && (

                    <p className="mt-3 text-sm text-slate-500">
                        No registered models are available.
                    </p>

                )}

                {selectedModel && (

                    <>

                        <dl className="mt-5 grid grid-cols-1 gap-5 rounded-lg bg-slate-50 p-5 sm:grid-cols-2">

                            <div>

                                <dt className="text-xs text-slate-500">
                                    Model Version
                                </dt>

                                <dd className="mt-1 font-semibold text-slate-800">
                                    {selectedModel.model_version}
                                </dd>

                            </div>

                            <div>

                                <dt className="text-xs text-slate-500">
                                    Training Dataset
                                </dt>

                                <dd className="mt-1 font-semibold text-slate-800">
                                    {selectedModel.training_dataset}
                                </dd>

                            </div>

                            <div>

                                <dt className="text-xs text-slate-500">
                                    Classification Threshold
                                </dt>

                                <dd className="mt-1 font-semibold text-slate-800">

                                    {selectedModel.classification_threshold.toFixed(2)}

                                    {' ('}

                                    {formatPercentage(
                                        selectedModel.classification_threshold,
                                    )}

                                    {')'}

                                </dd>

                            </div>

                            <div>

                                <dt className="text-xs text-slate-500">
                                    Software Metrics
                                </dt>

                                <dd className="mt-1 font-semibold text-slate-800">
                                    {selectedModel.number_of_features}
                                </dd>

                            </div>

                        </dl>

                        {selectedDataset && (

                            <div className="mt-4 flex items-center gap-2">

                                {compatible ? (

                                    <>

                                        <CheckCircle className="h-5 w-5 text-emerald-600" />

                                        <span className="text-sm font-medium text-emerald-700">
                      Compatible dataset and model schema
                    </span>

                                    </>

                                ) : (

                                    <>

                                        <AlertCircle className="h-5 w-5 text-red-600" />

                                        <span className="text-sm font-medium text-red-700">
                      Model is inactive or incompatible with this dataset.
                    </span>

                                    </>

                                )}

                            </div>

                        )}

                        <div className="mt-3 flex items-center gap-2">

                            {liveModelQuery.isPending ? (

                                <span className="text-sm text-slate-500">
                  Checking live model identity...
                </span>

                            ) : liveIdentityMatches ? (

                                <>

                                    <CheckCircle className="h-5 w-5 text-emerald-600" />

                                    <span className="text-sm font-medium text-emerald-700">
                    Registered model matches loaded ML model
                  </span>

                                </>

                            ) : (

                                <>

                                    <AlertCircle className="h-5 w-5 text-amber-600" />

                                    <span className="text-sm text-amber-700">

                    {liveModelQuery.isError

                        ? 'Live ML model verification unavailable.'

                        : 'Registered model does not match the currently loaded ML model.'}

                  </span>

                                </>

                            )}

                        </div>

                    </>

                )}

            </section>

            {/* =====================================
          STEP 4: EXECUTION
          ===================================== */}

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <h2 className="text-lg font-semibold text-slate-900">
                    4. Execute Analysis
                </h2>

                <p className="mt-2 text-sm leading-relaxed text-slate-500">

                    Execute the selected model against the stored
                    software metrics. Prediction probabilities,
                    classifications and risk rankings will be
                    preserved in the database.

                </p>

                {selectedDataset && selectedModel && (

                    <div className="mt-5 space-y-2 rounded-lg bg-slate-50 p-4 text-sm text-slate-600">

                        <p>
                            <strong>Dataset:</strong>{' '}
                            {selectedDataset.dataset_name}
                        </p>

                        <p>
                            <strong>Model:</strong>{' '}
                            {selectedModel.model_name}
                            {' v'}
                            {selectedModel.model_version}
                        </p>

                        <p>
                            <strong>Components:</strong>{' '}
                            {selectedDataset.total_components}
                        </p>

                    </div>

                )}

                <button
                    type="button"
                    disabled={!canExecute}
                    onClick={handleExecute}
                    className="mt-5 inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
                >

                    <PlayCircle className="h-5 w-5" />

                    {busy
                        ? 'Executing Analysis...'
                        : 'Execute Analysis'}

                </button>

                {!canExecute && !busy && (

                    <p className="mt-3 text-xs text-slate-500">

                        Select a project, dataset and compatible
                        active model with a matching live identity
                        to enable execution.

                    </p>

                )}

            </section>

            {busy && (

                <AnalysisProgress />

            )}

            {/* Execution failures */}

            {executeMutation.isError && (

                <div className="space-y-3">

                    <ErrorState
                        error={executeMutation.error}
                    />

                    <p className="rounded-lg bg-amber-50 p-4 text-sm text-amber-800">

                        Check the recent analysis history below
                        before submitting another request.
                        A failed or timed-out request may already
                        have created an analysis record.

                    </p>

                </div>

            )}

            {/* =====================================
          RECENT ANALYSES FOR SELECTED DATASET
          ===================================== */}

            {selectedDataset && (

                <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                    <div className="mb-5 flex flex-wrap items-center justify-between gap-3">

                        <div className="flex items-center gap-3">

                            <History className="h-5 w-5 text-blue-600" />

                            <h2 className="text-lg font-semibold text-slate-900">
                                Recent Dataset Analyses
                            </h2>

                        </div>

                        <button
                            type="button"
                            disabled={historyQuery.isFetching}
                            onClick={() => {
                                void historyQuery.refetch()
                            }}
                            className="text-sm font-medium text-blue-600 disabled:opacity-50"
                        >

                            Refresh History

                        </button>

                    </div>

                    {historyQuery.isPending ? (

                        <LoadingState message="Loading analysis history..." />

                    ) : historyQuery.isError ? (

                        <ErrorState
                            error={historyQuery.error}
                            onRetry={() => {
                                void historyQuery.refetch()
                            }}
                        />

                    ) : historyQuery.data.length === 0 ? (

                        <p className="text-sm text-slate-500">
                            No analyses have been executed for this dataset.
                        </p>

                    ) : (

                        <div className="divide-y divide-slate-100">

                            {historyQuery.data.slice(0, 5).map((analysis) => (

                                <Link
                                    key={analysis.id}
                                    to={`/analyses/${analysis.id}`}
                                    className="flex flex-wrap items-center justify-between gap-3 rounded-lg p-3 hover:bg-slate-50"
                                >

                                    <div>

                                        <p className="text-sm font-semibold text-slate-800">

                                            Analysis #{analysis.id}
                                            {' — '}
                                            {analysis.model_name}

                                        </p>

                                        <p className="mt-1 text-xs text-slate-500">
                                            {formatDate(analysis.started_at)}
                                        </p>

                                    </div>

                                    <AnalysisStatus status={analysis.status} />

                                </Link>

                            ))}

                        </div>

                    )}

                </section>

            )}

        </div>
    )
}