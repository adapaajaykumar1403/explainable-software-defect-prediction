import type {
    GlobalFeatureImportanceItem,
} from '../../types/explanation'

import type {
    MetricFeature,
} from '../../types/metrics'

import {
    METRIC_DEFINITIONS,
} from '../../config/metrics'

import {
    calculateImportanceShare,
} from '../../utils/explanations'

import {
    formatPercentage,
} from '../../utils/format'

interface GlobalImportanceTableProps {
    features: GlobalFeatureImportanceItem[]
}

export default function GlobalImportanceTable({
                                                  features,
                                              }: GlobalImportanceTableProps) {

    const totalImportance = features.reduce(

        (sum, item) =>
            sum + item.mean_absolute_shap,

        0,

    )

    return (

        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">

            <div className="border-b border-slate-200 p-5">

                <h2 className="text-lg font-semibold text-slate-900">
                    Software Metric Importance
                </h2>

                <p className="mt-2 text-sm text-slate-500">

                    Complete historical feature importance
                    rankings and software metric definitions.

                </p>

            </div>

            <div className="overflow-x-auto">

                <table className="w-full text-left text-sm">

                    <thead className="bg-slate-50 text-slate-600">

                    <tr>

                        <th className="px-4 py-3">Rank</th>

                        <th className="px-4 py-3">Feature</th>

                        <th className="px-4 py-3">Metric Definition</th>

                        <th className="whitespace-nowrap px-4 py-3 text-right">
                            Mean |SHAP|
                        </th>

                        <th className="whitespace-nowrap px-4 py-3 text-right">
                            Importance Share
                        </th>

                    </tr>

                    </thead>

                    <tbody className="divide-y divide-slate-100">

                    {features.map((item) => {

                        const definition =
                            METRIC_DEFINITIONS[
                                item.feature as MetricFeature
                                ]

                        const share = calculateImportanceShare(

                            item.mean_absolute_shap,

                            totalImportance,

                        )

                        return (

                            <tr
                                key={item.importance_id}
                                className="hover:bg-slate-50"
                            >

                                <td className="px-4 py-4">

                    <span className={
                        item.rank <= 3
                            ? 'rounded-lg bg-blue-100 px-2.5 py-1.5 font-semibold text-blue-700'
                            : 'font-medium text-slate-500'
                    }>

                      #{item.rank}

                    </span>

                                </td>

                                <td className="px-4 py-4 font-mono font-semibold text-slate-800">

                                    {item.feature}

                                </td>

                                <td className="min-w-64 px-4 py-4">

                                    <p className="font-medium text-slate-800">

                                        {definition.name}

                                    </p>

                                    <p className="mt-1 text-xs leading-relaxed text-slate-500">

                                        {definition.description}

                                    </p>

                                </td>

                                <td className="whitespace-nowrap px-4 py-4 text-right font-semibold tabular-nums text-slate-800">

                                    {item.mean_absolute_shap.toFixed(6)}

                                </td>

                                <td className="px-4 py-4">

                                    <div className="flex items-center justify-end gap-3">

                                        <div className="h-2 w-24 overflow-hidden rounded-full bg-slate-100">

                                            <div
                                                className="h-full rounded-full bg-blue-500"
                                                style={{
                                                    width:
                                                        share === null
                                                            ? '0%'
                                                            : formatPercentage(share),
                                                }}
                                            />

                                        </div>

                                        <span className="w-16 text-right tabular-nums text-slate-700">

                        {share === null
                            ? 'N/A'
                            : formatPercentage(share)}

                      </span>

                                    </div>

                                </td>

                            </tr>

                        )
                    })}

                    </tbody>

                </table>

            </div>

            <p className="border-t border-slate-200 p-4 text-xs text-slate-500">

                All {features.length} software metrics are shown.
                Values are rounded for display only.

            </p>

        </section>
    )
}