import { useState } from 'react'

import type { FormEvent } from 'react'

import {
    FolderPlus,
    LoaderCircle,
    X,
} from 'lucide-react'

import { useCreateProject } from '../../hooks/useProjects'

import ErrorState from '../common/ErrorState'

interface CreateProjectFormProps {
    onCancel: () => void
    onCreated: () => void
}

export default function CreateProjectForm({
                                              onCancel,
                                              onCreated,
                                          }: CreateProjectFormProps) {

    const [projectName, setProjectName] = useState('')

    const [description, setDescription] = useState('')

    const [validationError, setValidationError] = useState('')

    const createMutation = useCreateProject()

    function handleSubmit(event: FormEvent<HTMLFormElement>) {

        event.preventDefault()

        if (createMutation.isPending) {
            return
        }

        setValidationError('')

        const name = projectName.trim()

        if (!name) {

            setValidationError('Project name is required.')

            return
        }

        createMutation.mutate({

            project_name: name,

            description: description.trim(),

        }, {
            onSuccess: () => onCreated(),
        })
    }

    return (

        <section className="mb-6 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

            <div className="mb-6 flex items-center justify-between">

                <div className="flex items-center gap-3">

                    <FolderPlus className="h-6 w-6 text-blue-600" />

                    <h2 className="text-xl font-semibold text-slate-800">
                        Create Project
                    </h2>

                </div>

                <button
                    type="button"
                    aria-label="Close project form"
                    disabled={createMutation.isPending}
                    onClick={onCancel}
                    className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 disabled:opacity-50"
                >
                    <X className="h-5 w-5" />
                </button>

            </div>

            <form
                onSubmit={handleSubmit}
                className="space-y-5"
            >

                <div>

                    <label
                        htmlFor="project-name"
                        className="mb-2 block text-sm font-medium text-slate-700"
                    >
                        Project Name *
                    </label>

                    <input
                        id="project-name"
                        type="text"
                        required
                        value={projectName}
                        disabled={createMutation.isPending}
                        onChange={(event) =>
                            setProjectName(event.target.value)
                        }
                        placeholder="Example: Apache Camel"
                        className="w-full rounded-lg border border-slate-300 px-4 py-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
                    />

                </div>

                <div>

                    <label
                        htmlFor="project-description"
                        className="mb-2 block text-sm font-medium text-slate-700"
                    >
                        Description
                    </label>

                    <textarea
                        id="project-description"
                        rows={4}
                        value={description}
                        disabled={createMutation.isPending}
                        onChange={(event) =>
                            setDescription(event.target.value)
                        }
                        placeholder="Describe the software project..."
                        className="w-full resize-y rounded-lg border border-slate-300 px-4 py-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
                    />

                </div>

                {validationError && (
                    <p role="alert" className="text-sm text-red-600">
                        {validationError}
                    </p>
                )}

                {createMutation.isError && (
                    <ErrorState error={createMutation.error} />
                )}

                <div className="flex flex-wrap justify-end gap-3">

                    <button
                        type="button"
                        onClick={onCancel}
                        disabled={createMutation.isPending}
                        className="rounded-lg border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-600 hover:bg-slate-50 disabled:opacity-50"
                    >
                        Cancel
                    </button>

                    <button
                        type="submit"
                        disabled={createMutation.isPending}
                        className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
                    >

                        {createMutation.isPending && (
                            <LoaderCircle className="h-4 w-4 animate-spin" />
                        )}

                        {createMutation.isPending
                            ? 'Creating...'
                            : 'Create Project'}

                    </button>

                </div>

            </form>

        </section>
    )
}