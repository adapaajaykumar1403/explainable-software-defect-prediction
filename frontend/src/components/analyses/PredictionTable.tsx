import { useState } from 'react'

import {
    Search,
    ChevronLeft,
    ChevronRight,
} from 'lucide-react'

import type {
    PredictionResponse,
} from '../../types/analysis'

import { formatPercentage } from '../../utils/format'

import PredictionLabel from './PredictionLabel'

interface PredictionTableProps {
    predictions: PredictionResponse[]
}

type PredictionFilter =
    | 'all'
    | 'defective'
    | 'non-defective'

type OutcomeFilter =
    | 'all'
    | 'correct'
    | 'incorrect'
    | 'unknown'

export default function PredictionTable({
                                            predictions,
                                        }: PredictionTableProps) {

    const [search, setSearch] = useState('')

    const [page, setPage] = useState(1)

    const [pageSize, setPageSize] = useState(25)

    const [predictionFilter, setPredictionFilter] =
        useState<PredictionFilter>('all')

    const [outcomeFilter, setOutcomeFilter] =
        useState<OutcomeFilter>('all')

    const searchTerm = search.trim().toLowerCase()

    const filtered = predictions.filter((prediction) => {

        const matchesSearch =
            prediction.component
                .toLowerCase()
                .includes(searchTerm)

        const matchesPrediction =
            predictionFilter === 'all' ||
            (
                predictionFilter === 'defective' &&
                prediction.predicted_defect === 1
            ) ||
            (
                predictionFilter === 'non-defective' &&
                prediction.predicted_defect === 0
            )

        const actual = prediction.actual_defect_label

        const predicted = prediction.predicted_defect

        const matchesOutcome =
            outcomeFilter === 'all' ||
            (
                outcomeFilter === 'correct' &&
                actual !== null &&
                actual === predicted
            ) ||
            (
                outcomeFilter === 'incorrect' &&
                actual !== null &&
                actual !== predicted
            ) ||
            (
                outcomeFilter === 'unknown' &&
                actual === null
            )

        return (
            matchesSearch &&
            matchesPrediction &&
            matchesOutcome
        )
    })

    const totalPages = Math.max(
        1,
        Math.ceil(filtered.length / pageSize),
    )

    const currentPage = Math.min(page, totalPages)

    const startIndex = (currentPage - 1) * pageSize

    const visiblePredictions = filtered.slice(
        startIndex,
        startIndex + pageSize,
    )

    return (
        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

            <div className="border-b border-slate-200 p-5">

                <h2 className="text-lg font-semibold text-slate-900">
                    Prediction Results
                </h2>

                <p className="mt-1 text-sm text-slate-500">
                    Historical predictions in original component order.
                </p>

                <div className="mt-5 flex flex-wrap gap-3">

                    {/* Component search */}

                    <div className="relative min-w-48 flex-1">

                        <Search className="absolute left-3 top-3 h-4 w-4 text-slate-400" />

                        <input
                            type="search"
                            aria-label="Search predictions"
                            value={search}
                            onChange={(event) => {
                                setSearch(event.target.value)
                                setPage(1)
                            }}
                            placeholder="Search component..."
                            className="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-4 text-sm outline-none focus:border-blue-500"
                        />

                    </div>

                    {/* Predicted class filter */}

                    <select
                        aria-label="Filter predicted class"
                        value={predictionFilter}
                        onChange={(event) => {
                            setPredictionFilter(
                                event.target.value as PredictionFilter,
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

                    {/* Prediction correctness filter */}

                    <select
                        aria-label="Filter prediction outcome"
                        value={outcomeFilter}
                        onChange={(event) => {
                            setOutcomeFilter(
                                event.target.value as OutcomeFilter,
                            )
                            setPage(1)
                        }}
                        className="rounded-lg border border-slate-300 bg-white px-3 py-2.5 text-sm"
                    >
                        <option value="all">
                            All outcomes
                        </option>

                        <option value="correct">
                            Correct predictions
                        </option>

                        <option value="incorrect">
                            Incorrect predictions
                        </option>

                        <option value="unknown">
                            Unknown actual label
                        </option>
                    </select>

                    {/* Page size */}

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

            {visiblePredictions.length === 0 ? (

                <div className="p-12 text-center text-sm text-slate-500">
                    No matching predictions.
                </div>

            ) : (

                <div className="overflow-x-auto">

                    <table className="w-full whitespace-nowrap text-left text-sm">

                        <thead className="bg-slate-50 text-slate-600">

                        <tr>
                            <th className="px-4 py-3">#</th>
                            <th className="px-4 py-3">Component</th>
                            <th className="px-4 py-3">Probability</th>
                            <th className="px-4 py-3">Prediction</th>
                            <th className="px-4 py-3">Actual Label</th>
                            <th className="px-4 py-3">Outcome</th>
                            <th className="px-4 py-3">Risk Rank</th>
                        </tr>

                        </thead>

                        <tbody className="divide-y divide-slate-100">

                        {visiblePredictions.map((prediction) => {

                            const actual =
                                prediction.actual_defect_label

                            const correct =
                                actual === prediction.predicted_defect

                            return (
                                <tr
                                    key={prediction.id}
                                    className="hover:bg-slate-50"
                                >

                                    <td className="px-4 py-3 text-slate-500">
                                        {prediction.component_order + 1}
                                    </td>

                                    <td
                                        title={prediction.component}
                                        className="max-w-xs truncate px-4 py-3 font-medium text-slate-800"
                                    >
                                        {prediction.component}
                                    </td>

                                    <td className="px-4 py-3">

                                        <div className="flex items-center gap-2">

                                            <div
                                                aria-hidden="true"
                                                className="h-2 w-20 overflow-hidden rounded-full bg-slate-100"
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

                                            <span className="tabular-nums text-slate-700">
                          {formatPercentage(
                              prediction.defect_probability,
                          )}
                        </span>

                                        </div>

                                    </td>

                                    <td className="px-4 py-3">
                                        <PredictionLabel
                                            label={prediction.predicted_defect}
                                        />
                                    </td>

                                    <td className="px-4 py-3">
                                        <PredictionLabel label={actual} />
                                    </td>

                                    <td className="px-4 py-3">

                                        {actual === null ? (

                                            <span className="text-slate-400">
                          N/A
                        </span>

                                        ) : correct ? (

                                            <span className="font-medium text-emerald-600">
                          Correct
                        </span>

                                        ) : (

                                            <span className="font-medium text-red-600">
                          Incorrect
                        </span>

                                        )}

                                    </td>

                                    <td className="px-4 py-3 font-semibold tabular-nums text-slate-700">
                                        #{prediction.risk_rank}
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
                    {' '}of {filtered.length} predictions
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