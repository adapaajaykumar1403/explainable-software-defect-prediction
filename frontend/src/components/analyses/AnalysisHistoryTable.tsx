import {
    ArrowRight,
    History,
} from 'lucide-react'

import { Link } from 'react-router'

import type {
    AnalysisResponse,
} from '../../types/analysis'

import {
    formatDate,
    formatPercentage,
} from '../../utils/format'

import AnalysisStatus from './AnalysisStatus'

import EmptyState from '../common/EmptyState'

interface AnalysisHistoryTableProps {
    analyses: AnalysisResponse[]
}

export default function AnalysisHistoryTable({
                                                 analyses,
                                             }: AnalysisHistoryTableProps) {

    if (analyses.length === 0) {

        return (
            <EmptyState
                title="No matching analyses"
                description="No historical analyses match the selected dataset and filters."
                icon={History}
            />
        )
    }

    return (
        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

            <div className="overflow-x-auto">

                <table className="w-full whitespace-nowrap text-left text-sm">

                    <thead className="bg-slate-50 text-slate-600">

                    <tr>
                        <th className="px-4 py-4">Analysis</th>
                        <th className="px-4 py-4">Model</th>
                        <th className="px-4 py-4">Status</th>
                        <th className="px-4 py-4">Components</th>
                        <th className="px-4 py-4">Defective</th>
                        <th className="px-4 py-4">Defect Rate</th>
                        <th className="px-4 py-4">Started At</th>
                        <th className="px-4 py-4">Execution</th>
                        <th className="px-4 py-4">Action</th>
                    </tr>

                    </thead>

                    <tbody className="divide-y divide-slate-100">

                    {analyses.map((analysis) => {

                        const defectRate =
                            analysis.status === 'COMPLETED' &&
                            analysis.predicted_defective !== null &&
                            analysis.total_components > 0

                                ? analysis.predicted_defective /
                                analysis.total_components

                                : null

                        return (
                            <tr
                                key={analysis.id}
                                className="hover:bg-slate-50"
                            >

                                <td className="px-4 py-4">

                                    <p className="font-semibold text-slate-900">
                                        Analysis #{analysis.id}
                                    </p>

                                    <p
                                        title={analysis.dataset_name}
                                        className="mt-1 max-w-48 truncate text-xs text-slate-500"
                                    >
                                        {analysis.dataset_name}
                                    </p>

                                </td>

                                <td className="px-4 py-4">

                                    <p className="font-medium text-slate-700">
                                        {analysis.model_name}
                                    </p>

                                    <p className="mt-1 text-xs text-slate-500">
                                        v{analysis.model_version}
                                    </p>

                                </td>

                                <td className="px-4 py-4">
                                    <AnalysisStatus status={analysis.status} />
                                </td>

                                <td className="px-4 py-4 tabular-nums">
                                    {analysis.total_components}
                                </td>

                                <td className="px-4 py-4 font-medium tabular-nums text-red-600">
                                    {analysis.predicted_defective ?? '—'}
                                </td>

                                <td className="px-4 py-4 tabular-nums">
                                    {defectRate === null
                                        ? '—'
                                        : formatPercentage(defectRate)}
                                </td>

                                <td className="px-4 py-4 text-xs text-slate-600">
                                    {formatDate(analysis.started_at)}
                                </td>

                                <td className="px-4 py-4 tabular-nums text-slate-600">

                                    {analysis.execution_time_ms === null
                                        ? '—'
                                        : `${analysis.execution_time_ms} ms`}

                                </td>

                                <td className="px-4 py-4">

                                    <Link
                                        to={`/analyses/${analysis.id}`}
                                        className="inline-flex items-center gap-2 font-medium text-blue-600 hover:text-blue-800"
                                    >

                                        View

                                        <ArrowRight className="h-4 w-4" />

                                    </Link>

                                </td>

                            </tr>
                        )
                    })}

                    </tbody>

                </table>

            </div>

        </section>
    )
}