import { useState } from 'react'

import {
    Search,
    ChevronLeft,
    ChevronRight,
    CheckCircle,
} from 'lucide-react'

import type {
    PredictionResponse,
} from '../../types/analysis'

import {
    formatPercentage,
} from '../../utils/format'

import PredictionLabel from '../analyses/PredictionLabel'

interface RiskRankingTableProps {
    rankings: PredictionResponse[]
    selectedCount: number
}

type ScopeFilter =
    | 'all'
    | 'selected'
    | 'remaining'

type ClassFilter =
    | 'all'
    | 'defective'
    | 'non-defective'

export default function RiskRankingTable({
                                             rankings,
                                             selectedCount,
                                         }: RiskRankingTableProps) {

    const [search, setSearch] = useState('')

    const [scope, setScope] =
        useState<ScopeFilter>('all')

    const [classFilter, setClassFilter] =
        useState<ClassFilter>('all')

    const [page, setPage] = useState(1)

    const [pageSize, setPageSize] = useState(25)

    const searchTerm = search.trim().toLowerCase()

    const filtered = rankings.filter((prediction) => {

        const selected =
            prediction.risk_rank <= selectedCount

        const matchesScope =

            scope === 'all' ||

            (scope === 'selected' && selected) ||

            (scope === 'remaining' && !selected)

        const matchesClass =

            classFilter === 'all' ||

            (
                classFilter === 'defective' &&
                prediction.predicted_defect === 1
            ) ||

            (
                classFilter === 'non-defective' &&
                prediction.predicted_defect === 0
            )

        const matchesSearch =
            prediction.component
                .toLowerCase()
                .includes(searchTerm)

        return (
            matchesScope &&
            matchesClass &&
            matchesSearch
        )
    })

    const totalPages = Math.max(
        1,
        Math.ceil(filtered.length / pageSize),
    )

    const currentPage = Math.min(page, totalPages)

    const startIndex =
        (currentPage - 1) * pageSize

    const visible = filtered.slice(
        startIndex,
        startIndex + pageSize,
    )

    return (

        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

            <div className="border-b border-slate-200 p-5">

                <h2 className="text-lg font-semibold text-slate-900">

                    Risk-Ranked Software Components

                </h2>

                <p className="mt-2 text-sm text-slate-500">

                    Components are displayed in their original
                    persisted risk order.

                </p>

                <div className="mt-5 flex flex-wrap gap-3">

                    <div className="relative min-w-48 flex-1">

                        <Search className="absolute left-3 top-3 h-4 w-4 text-slate-400" />

                        <input
                            type="search"
                            aria-label="Search ranked components"
                            placeholder="Search component name..."
                            value={search}
                            onChange={(event) => {

                                setSearch(event.target.value)

                                setPage(1)

                            }}
                            className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-4 text-sm outline-none focus:border-blue-500"
                        />

                    </div>

                    <select
                        aria-label="Filter by testing budget"
                        value={scope}
                        onChange={(event) => {

                            setScope(
                                event.target.value as ScopeFilter,
                            )

                            setPage(1)

                        }}
                        className="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm"
                    >

                        <option value="all">
                            All components
                        </option>

                        <option value="selected">
                            Selected Top-K
                        </option>

                        <option value="remaining">
                            Outside Top-K
                        </option>

                    </select>

                    <select
                        aria-label="Filter predicted defect class"
                        value={classFilter}
                        onChange={(event) => {

                            setClassFilter(
                                event.target.value as ClassFilter,
                            )

                            setPage(1)

                        }}
                        className="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm"
                    >

                        <option value="all">
                            All predictions
                        </option>

                        <option value="defective">
                            Predicted defective
                        </option>

                        <option value="non-defective">
                            Predicted non-defective
                        </option>

                    </select>

                    <select
                        aria-label="Rows per page"
                        value={pageSize}
                        onChange={(event) => {

                            setPageSize(Number(event.target.value))

                            setPage(1)

                        }}
                        className="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm"
                    >

                        <option value={10}>10 rows</option>
                        <option value={25}>25 rows</option>
                        <option value={50}>50 rows</option>
                        <option value={100}>100 rows</option>

                    </select>

                </div>

                <div className="mt-4 flex items-center gap-2 text-sm text-blue-700">

                    <CheckCircle className="h-4 w-4" />

                    Top {selectedCount} components are included
                    in the current testing budget.

                </div>

            </div>

            {visible.length === 0 ? (

                <div className="p-12 text-center text-sm text-slate-500">

                    No ranked components match the selected filters.

                </div>

            ) : (

                <div className="overflow-x-auto">

                    <table className="w-full whitespace-nowrap text-left text-sm">

                        <thead className="bg-slate-50 text-slate-600">

                        <tr>

                            <th className="px-4 py-3">Risk Rank</th>

                            <th className="px-4 py-3">Component</th>

                            <th className="px-4 py-3">Defect Probability</th>

                            <th className="px-4 py-3">Prediction</th>

                            <th className="px-4 py-3">Actual Label</th>

                            <th className="px-4 py-3">Inspection Status</th>

                        </tr>

                        </thead>

                        <tbody className="divide-y divide-slate-100">

                        {visible.map((prediction) => {

                            const selected =
                                prediction.risk_rank <= selectedCount

                            return (

                                <tr
                                    key={prediction.id}
                                    className={
                                        selected
                                            ? 'bg-blue-50/40 hover:bg-blue-50'
                                            : 'hover:bg-slate-50'
                                    }
                                >

                                    <td className="px-4 py-4">

                      <span className={
                          selected

                              ? 'inline-flex rounded-lg bg-blue-100 px-3 py-1 font-semibold tabular-nums text-blue-800'

                              : 'inline-flex rounded-lg bg-slate-100 px-3 py-1 font-semibold tabular-nums text-slate-600'
                      }>

                        #{prediction.risk_rank}

                      </span>

                                    </td>

                                    <td
                                        title={prediction.component}
                                        className="max-w-xs truncate px-4 py-4 font-medium text-slate-800"
                                    >

                                        {prediction.component}

                                    </td>

                                    <td className="px-4 py-4">

                                        <div className="flex items-center gap-3">

                                            <div
                                                aria-hidden="true"
                                                className="h-2 w-24 overflow-hidden rounded-full bg-slate-200"
                                            >

                                                <div
                                                    className={
                                                        prediction.predicted_defect === 1
                                                            ? 'h-full rounded-full bg-red-500'
                                                            : 'h-full rounded-full bg-emerald-500'
                                                    }
                                                    style={{
                                                        width: formatPercentage(
                                                            prediction.defect_probability,
                                                        ),
                                                    }}
                                                />

                                            </div>

                                            <span className="font-medium tabular-nums text-slate-700">

                          {formatPercentage(
                              prediction.defect_probability,
                          )}

                        </span>

                                        </div>

                                    </td>

                                    <td className="px-4 py-4">

                                        <PredictionLabel
                                            label={prediction.predicted_defect}
                                        />

                                    </td>

                                    <td className="px-4 py-4">

                                        <PredictionLabel
                                            label={prediction.actual_defect_label}
                                        />

                                    </td>

                                    <td className="px-4 py-4">

                                        {selected ? (

                                            <span className="inline-flex items-center gap-1.5 rounded-full bg-blue-100 px-3 py-1 text-xs font-medium text-blue-700">

                          <CheckCircle className="h-3.5 w-3.5" />

                          Selected

                        </span>

                                        ) : (

                                            <span className="text-xs text-slate-500">

                          Outside Budget

                        </span>

                                        )}

                                    </td>

                                </tr>

                            )
                        })}

                        </tbody>

                    </table>

                </div>

            )}

            <footer className="flex flex-wrap items-center justify-between gap-4 border-t border-slate-200 p-4">

                <p className="text-sm text-slate-500">

                    Showing{' '}

                    {filtered.length === 0 ? 0 : startIndex + 1}

                    {' – '}

                    {Math.min(
                        startIndex + pageSize,
                        filtered.length,
                    )}

                    {' '}of {filtered.length} components

                </p>

                <div className="flex items-center gap-3">

                    <button
                        type="button"
                        aria-label="Previous page"
                        disabled={currentPage <= 1}
                        onClick={() => setPage(currentPage - 1)}
                        className="rounded-lg border border-slate-200 p-2 hover:bg-slate-100 disabled:opacity-40"
                    >

                        <ChevronLeft className="h-4 w-4" />

                    </button>

                    <span className="text-sm text-slate-600">

            Page {currentPage} of {totalPages}

          </span>

                    <button
                        type="button"
                        aria-label="Next page"
                        disabled={currentPage >= totalPages}
                        onClick={() => setPage(currentPage + 1)}
                        className="rounded-lg border border-slate-200 p-2 hover:bg-slate-100 disabled:opacity-40"
                    >

                        <ChevronRight className="h-4 w-4" />

                    </button>

                </div>

            </footer>

        </section>
    )
}