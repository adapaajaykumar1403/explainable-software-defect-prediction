import { useState } from 'react'

import {
    Plus,
    Search,
    FolderOpen,
    CheckCircle,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'

import LoadingState from '../components/common/LoadingState'

import ErrorState from '../components/common/ErrorState'

import EmptyState from '../components/common/EmptyState'

import CreateProjectForm from '../components/projects/CreateProjectForm'

import ProjectCard from '../components/projects/ProjectCard'

import { useProjects } from '../hooks/useProjects'

export default function ProjectsPage() {

    const [showCreateForm, setShowCreateForm] = useState(false)

    const [search, setSearch] = useState('')

    const [successMessage, setSuccessMessage] = useState('')

    const projectsQuery = useProjects()

    const projects = projectsQuery.data ?? []

    const searchTerm = search.trim().toLowerCase()

    const filteredProjects = projects.filter((project) =>

        project.project_name.toLowerCase().includes(searchTerm) ||

        (project.description ?? '')
            .toLowerCase()
            .includes(searchTerm),
    )

    return (

        <div>

            <PageHeader
                title="Projects"
                description="Create and manage software projects and their associated datasets."
                actions={

                    <button
                        type="button"
                        onClick={() => {

                            setSuccessMessage('')

                            setShowCreateForm(true)

                        }}
                        disabled={showCreateForm}
                        className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
                    >

                        <Plus className="h-5 w-5" />

                        New Project

                    </button>

                }
            />

            {successMessage && (

                <div
                    role="status"
                    className="mb-6 flex items-center gap-3 rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700"
                >

                    <CheckCircle className="h-5 w-5" />

                    {successMessage}

                </div>

            )}

            {showCreateForm && (

                <CreateProjectForm

                    onCancel={() => setShowCreateForm(false)}

                    onCreated={() => {

                        setShowCreateForm(false)

                        setSearch('')

                        setSuccessMessage('Project created successfully.')

                    }}

                />

            )}

            <div className="mb-5 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">

                <div className="relative w-full sm:max-w-md">

                    <Search className="absolute left-3 top-3 h-5 w-5 text-slate-400" />

                    <input
                        type="search"
                        aria-label="Search projects"
                        value={search}
                        onChange={(event) => setSearch(event.target.value)}
                        placeholder="Search projects..."
                        className="w-full rounded-lg border border-slate-300 bg-white py-3 pl-10 pr-4 text-sm outline-none focus:border-blue-500"
                    />

                </div>

                {projectsQuery.isSuccess && (

                    <p className="text-sm text-slate-500">

                        {filteredProjects.length} of {projects.length} projects

                    </p>

                )}

            </div>

            {projectsQuery.isPending ? (

                <LoadingState message="Loading software projects..." />

            ) : projectsQuery.isError ? (

                <ErrorState
                    error={projectsQuery.error}
                    onRetry={() => {
                        void projectsQuery.refetch()
                    }}
                />

            ) : filteredProjects.length === 0 ? (

                <EmptyState
                    title={searchTerm
                        ? 'No matching projects'
                        : 'No projects available'}
                    description={searchTerm
                        ? 'Try another search term.'
                        : 'Create your first software project to get started.'}
                    icon={FolderOpen}
                />

            ) : (

                <div className="grid grid-cols-1 gap-5 md:grid-cols-2 2xl:grid-cols-3">

                    {filteredProjects.map((project) => (

                        <ProjectCard
                            key={project.id}
                            project={project}
                        />

                    ))}

                </div>

            )}

        </div>
    )
}