import type {
    PredictionResponse,
} from '../../types/analysis'

import {
    calculateTopK,
} from '../../utils/prioritization'

import {
    formatPercentage,
} from '../../utils/format'

interface BudgetComparisonTableProps {
    rankings: PredictionResponse[]
}

const budgets = [10, 20, 30, 40, 50, 100]

function percentage(
    value: number | null,
): string {

    return value === null
        ? 'N/A'
        : formatPercentage(value)
}

export default function BudgetComparisonTable({
                                                  rankings,
                                              }: BudgetComparisonTableProps) {

    const results = budgets.map(
        (budget) => calculateTopK(rankings, budget),
    )

    return (

        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

            <div className="border-b border-slate-200 p-5">

                <h2 className="text-lg font-semibold text-slate-900">

                    Testing Budget Comparison

                </h2>

                <p className="mt-2 text-sm text-slate-500">

                    Compare defect discovery across different
                    component inspection budgets.

                </p>

            </div>

            <div className="overflow-x-auto">

                <table className="w-full whitespace-nowrap text-left text-sm">

                    <thead className="bg-slate-50 text-slate-600">

                    <tr>

                        <th className="px-4 py-3">Budget</th>

                        <th className="px-4 py-3">Top-K</th>

                        <th className="px-4 py-3">Actual Defects</th>

                        <th className="px-4 py-3">Precision@K</th>

                        <th className="px-4 py-3">Recall@K</th>

                        <th className="px-4 py-3">Random Expected</th>

                        <th className="px-4 py-3">Lift@K</th>

                    </tr>

                    </thead>

                    <tbody className="divide-y divide-slate-100">

                    {results.map((result) => (

                        <tr
                            key={result.requestedBudget}
                            className="hover:bg-slate-50"
                        >

                            <td className="px-4 py-4 font-semibold text-blue-600">

                                {result.requestedBudget}%

                            </td>

                            <td className="px-4 py-4 tabular-nums">

                                {result.selectedComponents}

                            </td>

                            <td className="px-4 py-4 font-medium tabular-nums text-red-600">

                                {result.actualDefectiveInTopK ?? 'N/A'}

                            </td>

                            <td className="px-4 py-4 tabular-nums">

                                {percentage(result.precisionAtK)}

                            </td>

                            <td className="px-4 py-4 font-medium tabular-nums text-emerald-600">

                                {percentage(result.recallAtK)}

                            </td>

                            <td className="px-4 py-4 tabular-nums">

                                {result.randomExpectedDefects === null
                                    ? 'N/A'
                                    : result.randomExpectedDefects.toFixed(2)}

                            </td>

                            <td className="px-4 py-4 font-semibold tabular-nums">

                                {result.liftAtK === null
                                    ? 'N/A'
                                    : `${result.liftAtK.toFixed(2)}×`}

                            </td>

                        </tr>

                    ))}

                    </tbody>

                </table>

            </div>

            <p className="border-t border-slate-200 p-4 text-xs text-slate-500">

                Top-K is rounded upward to the next whole
                component. All calculations use the original
                stored risk ordering.

            </p>

        </section>
    )
}