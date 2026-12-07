import {
    FileSpreadsheet,
    ArrowRight,
    Database,
} from 'lucide-react'

import { Link } from 'react-router'

import type {
    DatasetResponse,
} from '../../types/dataset'

import {
    formatDate,
    formatNumber,
} from '../../utils/format'

import EmptyState from '../common/EmptyState'

interface DatasetListProps {
    datasets: DatasetResponse[]
}

export default function DatasetList({
                                        datasets,
                                    }: DatasetListProps) {

    if (datasets.length === 0) {

        return (

            <EmptyState
                title="No datasets available"
                description="Upload a validated CSV dataset to this project."
                icon={Database}
            />

        )
    }

    return (

        <div className="grid grid-cols-1 gap-5 xl:grid-cols-2">

            {datasets.map((dataset) => (

                <article
                    key={dataset.id}
                    className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
                >

                    <div className="flex items-start gap-3">

                        <div className="shrink-0 rounded-xl bg-emerald-50 p-3">

                            <FileSpreadsheet className="h-6 w-6 text-emerald-600" />

                        </div>

                        <div className="min-w-0 flex-1">

                            <h3 className="break-words text-lg font-semibold text-slate-900">

                                {dataset.dataset_name}

                            </h3>

                            <p className="mt-1 break-all text-sm text-slate-500">

                                {dataset.source_filename}

                            </p>

                        </div>

                    </div>

                    <div className="mt-5 grid grid-cols-2 gap-4 rounded-lg bg-slate-50 p-4">

                        <div>

                            <p className="text-xs text-slate-500">
                                Project Version
                            </p>

                            <p className="mt-1 break-words font-semibold text-slate-800">
                                {dataset.project_version}
                            </p>

                        </div>

                        <div>

                            <p className="text-xs text-slate-500">
                                Components
                            </p>

                            <p className="mt-1 font-semibold text-slate-800">
                                {formatNumber(dataset.total_components)}
                            </p>

                        </div>

                        <div>

                            <p className="text-xs text-slate-500">
                                Actual Defective
                            </p>

                            <p className="mt-1 font-semibold text-red-600">

                                {dataset.actual_defective ?? 'Unknown'}

                            </p>

                        </div>

                        <div>

                            <p className="text-xs text-slate-500">
                                Actual Non-defective
                            </p>

                            <p className="mt-1 font-semibold text-emerald-600">

                                {dataset.actual_non_defective ?? 'Unknown'}

                            </p>

                        </div>

                    </div>

                    <div className="mt-4 flex flex-wrap items-center justify-between gap-2">

            <span className={
                dataset.actual_labels_available
                    ? 'rounded-full bg-emerald-50 px-3 py-1 text-xs font-medium text-emerald-700'
                    : 'rounded-full bg-amber-50 px-3 py-1 text-xs font-medium text-amber-700'
            }>

              {dataset.actual_labels_available
                  ? 'Labeled Dataset'
                  : 'Unlabeled Dataset'}

            </span>

                        <span className="text-xs text-slate-500">
              {formatDate(dataset.created_at)}
            </span>

                    </div>

                    <div className="mt-5 flex justify-end border-t border-slate-100 pt-4">

                        <Link
                            to={`/datasets/${dataset.id}`}
                            className="inline-flex items-center gap-2 text-sm font-semibold text-blue-600 hover:text-blue-800"
                        >

                            View Details

                            <ArrowRight className="h-4 w-4" />

                        </Link>

                    </div>

                </article>

            ))}

        </div>
    )
}