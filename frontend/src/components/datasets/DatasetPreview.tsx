import {
    Layers,
    Bug,
    ShieldCheck,
    ChartBar,
} from 'lucide-react'

import StatCard from '../common/StatCard'

import {
    METRIC_FEATURES,
} from '../../types/metrics'

import {
    METRIC_DEFINITIONS,
} from '../../config/metrics'

import type {
    DatasetPreviewResponse,
} from '../../types/dataset'

interface DatasetPreviewProps {
    preview: DatasetPreviewResponse
}

export default function DatasetPreview({
                                           preview,
                                       }: DatasetPreviewProps) {

    return (

        <section className="space-y-6">

            <div className="rounded-xl border border-emerald-200 bg-emerald-50 p-4">

                <p className="font-semibold text-emerald-800">
                    Dataset validation successful
                </p>

                <p className="mt-1 break-all text-sm text-emerald-700">
                    {preview.file_name}
                </p>

            </div>

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">

                <StatCard
                    title="Total Components"
                    value={preview.total_components}
                    icon={Layers}
                    color="blue"
                />

                <StatCard
                    title="Software Metrics"
                    value={preview.number_of_features}
                    icon={ChartBar}
                    color="violet"
                />

                <StatCard
                    title="Actual Defective"
                    value={preview.actual_defective ?? 'Unknown'}
                    icon={Bug}
                    color="red"
                />

                <StatCard
                    title="Actual Non-defective"
                    value={preview.actual_non_defective ?? 'Unknown'}
                    icon={ShieldCheck}
                    color="emerald"
                />

            </div>

            <div className="rounded-xl border border-slate-200 bg-white p-5">

                <h3 className="font-semibold text-slate-800">
                    Dataset Information
                </h3>

                <div className="mt-4 flex flex-wrap items-center gap-3">

          <span className="text-sm text-slate-500">
            Ground-truth labels:
          </span>

                    <span
                        className={
                            preview.actual_labels_available
                                ? 'rounded-full bg-emerald-50 px-3 py-1 text-xs font-medium text-emerald-700'
                                : 'rounded-full bg-amber-50 px-3 py-1 text-xs font-medium text-amber-700'
                        }
                    >

            {preview.actual_labels_available
                ? 'Available'
                : 'Not available'}

          </span>

                </div>

                {!preview.actual_labels_available && (

                    <p className="mt-3 text-sm text-slate-500">

                        Predictions can still be generated.
                        Evaluation against actual defect labels
                        will not be available.

                    </p>

                )}

            </div>

            <div className="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white">

                <div className="border-b border-slate-200 p-5">

                    <h3 className="font-semibold text-slate-800">
                        Sample Software Components
                    </h3>

                    <p className="mt-1 text-sm text-slate-500">

                        Showing {preview.sample_components.length}
                        {' '}of {preview.total_components} components.

                    </p>

                </div>

                <div className="overflow-x-auto">

                    <table className="w-full whitespace-nowrap text-left text-sm">

                        <thead className="bg-slate-50 text-slate-600">

                        <tr>

                            <th className="px-4 py-3 font-semibold">
                                Component
                            </th>

                            {METRIC_FEATURES.map((feature) => (

                                <th
                                    key={feature}
                                    title={METRIC_DEFINITIONS[feature].name}
                                    className="px-4 py-3 text-right font-semibold"
                                >

                                    {feature}

                                </th>

                            ))}

                        </tr>

                        </thead>

                        <tbody className="divide-y divide-slate-100">

                        {preview.sample_components.map((component) => (

                            <tr
                                key={component.component}
                                className="hover:bg-slate-50"
                            >

                                <td
                                    className="max-w-xs truncate px-4 py-3 font-medium text-slate-700"
                                    title={component.component}
                                >

                                    {component.component}

                                </td>

                                {METRIC_FEATURES.map((feature) => (

                                    <td
                                        key={feature}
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

            </div>

        </section>

    )
}