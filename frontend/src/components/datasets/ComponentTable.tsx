import { useState } from 'react'

import {
    Search,
    ChevronLeft,
    ChevronRight,
} from 'lucide-react'

import type {
    DatasetComponentResponse,
} from '../../types/dataset'

import {
    METRIC_FEATURES,
} from '../../types/metrics'

import {
    METRIC_DEFINITIONS,
} from '../../config/metrics'

interface ComponentTableProps {
    components: DatasetComponentResponse[]
}

export default function ComponentTable({
                                           components,
                                       }: ComponentTableProps) {

    const [search, setSearch] = useState('')

    const [page, setPage] = useState(1)

    const [pageSize, setPageSize] = useState(25)

    const [labelFilter, setLabelFilter] = useState('all')

    const searchTerm = search.trim().toLowerCase()

    const filtered = components.filter((component) => {

        const matchesSearch =
            component.component.toLowerCase().includes(searchTerm)

        const matchesLabel =
            labelFilter === 'all' ||
            (labelFilter === 'defective' &&
                component.actual_defect_label === 1) ||
            (labelFilter === 'non-defective' &&
                component.actual_defect_label === 0) ||
            (labelFilter === 'unknown' &&
                component.actual_defect_label === null)

        return matchesSearch && matchesLabel
    })

    const totalPages = Math.max(
        1,
        Math.ceil(filtered.length / pageSize),
    )

    const currentPage = Math.min(page, totalPages)

    const startIndex = (currentPage - 1) * pageSize

    const visibleComponents = filtered.slice(
        startIndex,
        startIndex + pageSize,
    )

    return (

        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

            <div className="border-b border-slate-200 p-5">

                <h2 className="text-lg font-semibold text-slate-900">
                    Software Components
                </h2>

                <p className="mt-1 text-sm text-slate-500">

                    Explore stored component metrics and
                    available actual defect labels.

                </p>

                <div className="mt-5 flex flex-wrap gap-3">

                    <div className="relative min-w-0 flex-1">

                        <Search className="absolute left-3 top-3 h-4 w-4 text-slate-400" />

                        <input
                            type="search"
                            aria-label="Search software components"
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
                        aria-label="Filter by actual defect label"
                        value={labelFilter}
                        onChange={(event) => {

                            setLabelFilter(event.target.value)

                            setPage(1)

                        }}
                        className="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm"
                    >

                        <option value="all">All labels</option>

                        <option value="defective">Defective</option>

                        <option value="non-defective">Non-defective</option>

                        <option value="unknown">Unknown</option>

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

            </div>

            {visibleComponents.length === 0 ? (

                <div className="p-12 text-center text-sm text-slate-500">

                    No matching software components.

                </div>

            ) : (

                <div className="overflow-x-auto">

                    <table className="w-full whitespace-nowrap text-left text-sm">

                        <thead className="bg-slate-50 text-slate-600">

                        <tr>

                            <th className="px-4 py-3">#</th>

                            <th className="px-4 py-3">Component</th>

                            <th className="px-4 py-3">Actual Label</th>

                            {METRIC_FEATURES.map((feature) => (

                                <th
                                    key={feature}
                                    title={METRIC_DEFINITIONS[feature].name}
                                    className="px-4 py-3 text-right"
                                >

                                    {feature}

                                </th>

                            ))}

                        </tr>

                        </thead>

                        <tbody className="divide-y divide-slate-100">

                        {visibleComponents.map((component) => (

                            <tr
                                key={component.id}
                                className="hover:bg-slate-50"
                            >

                                <td className="px-4 py-3 text-slate-500">

                                    {component.component_order + 1}

                                </td>

                                <td
                                    title={component.component}
                                    className="max-w-xs truncate px-4 py-3 font-medium text-slate-700"
                                >

                                    {component.component}

                                </td>

                                <td className="px-4 py-3">

                    <span className={

                        component.actual_defect_label === 1

                            ? 'rounded-full bg-red-50 px-2.5 py-1 text-xs text-red-700'

                            : component.actual_defect_label === 0

                                ? 'rounded-full bg-emerald-50 px-2.5 py-1 text-xs text-emerald-700'

                                : 'rounded-full bg-slate-100 px-2.5 py-1 text-xs text-slate-500'
                    }>

                      {component.actual_defect_label === 1

                          ? 'Defective'

                          : component.actual_defect_label === 0

                              ? 'Non-defective'

                              : 'Unknown'}

                    </span>

                                </td>

                                {METRIC_FEATURES.map((feature) => (

                                    <td
                                        key={feature}
                                        title={String(component.metrics[feature])}
                                        className="px-4 py-3 text-right tabular-nums text-slate-600"
                                    >

                                        {Number(
                                            component.metrics[feature].toFixed(4),
                                        )}

                                    </td>

                                ))}

                            </tr>

                        ))}

                        </tbody>

                    </table>

                </div>

            )}

            <footer className="flex flex-wrap items-center justify-between gap-4 border-t border-slate-200 p-4">

                <p className="text-sm text-slate-500">

                    Showing{' '}

                    {filtered.length === 0 ? 0 : startIndex + 1}

                    {' – '}

                    {Math.min(startIndex + pageSize, filtered.length)}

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