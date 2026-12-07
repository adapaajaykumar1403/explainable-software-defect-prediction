import {
    FolderOpen,
    ArrowRight,
    CalendarDays,
} from 'lucide-react'

import { Link } from 'react-router'

import type {
    ProjectResponse,
} from '../../types/project'

import { formatDate } from '../../utils/format'

interface ProjectCardProps {
    project: ProjectResponse
}

export default function ProjectCard({
                                        project,
                                    }: ProjectCardProps) {

    return (

        <article className="flex flex-col rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <div className="flex items-start gap-4">

                <div className="shrink-0 rounded-xl bg-blue-50 p-3">

                    <FolderOpen className="h-7 w-7 text-blue-600" />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="break-words text-lg font-semibold text-slate-900">

                        {project.project_name}

                    </h2>

                    <p className="mt-2 break-words text-sm leading-relaxed text-slate-500">

                        {project.description || 'No description provided.'}

                    </p>

                </div>

            </div>

            <div className="mt-5 flex items-center gap-2 text-xs text-slate-500">

                <CalendarDays className="h-4 w-4 shrink-0" />

                Created: {formatDate(project.created_at)}

            </div>

            <div className="mt-auto pt-5">

                <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-4">

          <span className="text-xs text-slate-400">
            Project ID: {project.id}
          </span>

                    <Link
                        to={`/datasets?projectId=${project.id}`}
                        className="inline-flex items-center gap-2 text-sm font-semibold text-blue-600 hover:text-blue-800"
                    >

                        View Datasets

                        <ArrowRight className="h-4 w-4" />

                    </Link>

                </div>

            </div>

        </article>
    )
}