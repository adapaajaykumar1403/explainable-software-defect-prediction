import { useState } from 'react'

import {
    Link,
    useSearchParams,
} from 'react-router'

import {
    Database,
    Upload,
    FolderOpen,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'

import LoadingState from '../components/common/LoadingState'

import ErrorState from '../components/common/ErrorState'

import EmptyState from '../components/common/EmptyState'

import DatasetList from '../components/datasets/DatasetList'

import DatasetUploadForm from '../components/datasets/DatasetUploadForm'

import { useProjects } from '../hooks/useProjects'

import { useProjectDatasets } from '../hooks/useDatasets'

export default function DatasetsPage() {

    const [searchParams, setSearchParams] = useSearchParams()

    const [showUpload, setShowUpload] = useState(false)

    const projectsQuery = useProjects()

    const projects = projectsQuery.data ?? []

    const requestedProjectId = Number(
        searchParams.get('projectId'),
    )

    const selectedProject = projects.find(
        (project) => project.id === requestedProjectId,
    ) ?? projects[0]

    const projectId = selectedProject?.id ?? 0

    const datasetsQuery = useProjectDatasets(projectId)

    function selectProject(value: string) {

        setShowUpload(false)

        setSearchParams({
            projectId: value,
        })
    }

    return (

        <div>

            <PageHeader
                title="Datasets"
                description="Upload, validate and manage software metric datasets."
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
                    title="Create a project first"
                    description="Every software metric dataset must belong to a software project."
                    icon={FolderOpen}
                    action={

                        <Link
                            to="/projects"
                            className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white"
                        >

                            Go to Projects

                        </Link>

                    }
                />

            ) : (

                <>

                    <section className="mb-6 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

                        <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">

                            <div className="w-full sm:max-w-md">

                                <label
                                    htmlFor="selected-project"
                                    className="mb-2 block text-sm font-medium text-slate-700"
                                >

                                    Select Project

                                </label>

                                <select
                                    id="selected-project"
                                    value={projectId}
                                    onChange={(event) =>
                                        selectProject(event.target.value)
                                    }
                                    disabled={showUpload}
                                    className="w-full rounded-lg border border-slate-300 bg-white px-4 py-3 text-sm outline-none focus:border-blue-500 disabled:bg-slate-100"
                                >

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

                            <button
                                type="button"
                                onClick={() => setShowUpload(true)}
                                disabled={showUpload}
                                className="inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-3 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
                            >

                                <Upload className="h-4 w-4" />

                                Upload Dataset

                            </button>

                        </div>

                    </section>

                    {showUpload && (

                        <section className="mb-8">

                            <div className="mb-4 flex items-center justify-between gap-3">

                                <h2 className="font-semibold text-slate-700">

                                    Upload to {selectedProject?.project_name}

                                </h2>

                                <button
                                    type="button"
                                    onClick={() => setShowUpload(false)}
                                    className="text-sm font-medium text-slate-500 hover:text-slate-800"
                                >

                                    Close Upload Form

                                </button>

                            </div>

                            <DatasetUploadForm
                                key={projectId}
                                projectId={projectId}
                            />

                        </section>

                    )}

                    <div className="mb-5 flex flex-wrap items-center justify-between gap-3">

                        <div className="flex items-center gap-2">

                            <Database className="h-5 w-5 text-blue-600" />

                            <h2 className="text-xl font-semibold text-slate-900">

                                Stored Datasets

                            </h2>

                        </div>

                        {datasetsQuery.isSuccess && (

                            <span className="text-sm text-slate-500">

                {datasetsQuery.data.length} datasets

              </span>

                        )}

                    </div>

                    {datasetsQuery.isPending ? (

                        <LoadingState message="Loading project datasets..." />

                    ) : datasetsQuery.isError ? (

                        <ErrorState
                            error={datasetsQuery.error}
                            onRetry={() => {
                                void datasetsQuery.refetch()
                            }}
                        />

                    ) : (

                        <DatasetList
                            datasets={datasetsQuery.data}
                        />

                    )}

                </>

            )}

        </div>
    )
}