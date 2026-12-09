import { useState } from 'react'

import {
    Layers,
    ChartBar,
    TrendingUp,
    Target,
    Info,
} from 'lucide-react'

import { Link } from 'react-router'

import type {
    GlobalImportanceResponse,
} from '../../types/explanation'

import type {
    MetricFeature,
} from '../../types/metrics'

import {
    METRIC_DEFINITIONS,
} from '../../config/metrics'

import {
    calculateGlobalImportanceSummary,
} from '../../utils/explanations'

import {
    formatPercentage,
} from '../../utils/format'

import StatCard from '../common/StatCard'

import GlobalImportanceChart from '../charts/GlobalImportanceChart'

import GlobalImportanceTable from './GlobalImportanceTable'

import GlobalImportanceMetadata from './GlobalImportanceMetadata'

interface GlobalImportanceResultsProps {
    result: GlobalImportanceResponse
}

const chartOptions = [5, 10, 15, 20]

function displayPercentage(
    value: number | null,
): string {

    return value === null
        ? 'N/A'
        : formatPercentage(value)
}

export default function GlobalImportanceResults({
                                                    result,
                                                }: GlobalImportanceResultsProps) {

    const [topCount, setTopCount] = useState(10)

    const features = result.feature_importance

    const summary =
        calculateGlobalImportanceSummary(features)

    const topFeatureName = summary.topFeature

        ? METRIC_DEFINITIONS[
            summary.topFeature.feature as MetricFeature
            ].name

        : 'Not available'

    return (

        <div className="space-y-6">

            {/* Global explanation summary */}

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">

                <StatCard
                    title="Evaluated Components"
                    value={result.total_components}
                    icon={Layers}
                    color="blue"
                />

                <StatCard
                    title="Explained Software Metrics"
                    value={result.number_of_features}
                    icon={ChartBar}
                    color="violet"
                />

                <StatCard
                    title="Highest-ranked Feature"
                    value={
                        summary.topFeature?.feature ?? 'N/A'
                    }
                    description={topFeatureName}
                    icon={TrendingUp}
                    color="emerald"
                />

                <StatCard
                    title="Top 5 Importance Share"
                    value={displayPercentage(
                        summary.topFiveImportanceShare,
                    )}
                    description="Relative share of aggregate feature importance"
                    icon={Target}
                    color="amber"
                />

            </div>

            {/* Chart controls */}

            <section className="rounded-xl border border-slate-200 bg-white p-5">

                <div className="flex flex-wrap items-center justify-between gap-3">

                    <div>

                        <h2 className="font-semibold text-slate-800">

                            Visualization Settings

                        </h2>

                        <p className="mt-1 text-xs text-slate-500">

                            Change the displayed feature count without
                            modifying the stored explanation.

                        </p>

                    </div>

                    <div className="flex flex-wrap gap-2">

                        {chartOptions.map((count) => (

                            <button
                                key={count}
                                type="button"
                                aria-pressed={topCount === count}
                                onClick={() => setTopCount(count)}
                                className={
                                    topCount === count
                                        ? 'rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white'
                                        : 'rounded-lg border border-slate-200 px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-50'
                                }
                            >

                                {count === 20
                                    ? 'All 20'
                                    : `Top ${count}`}

                            </button>

                        ))}

                    </div>

                </div>

            </section>

            <GlobalImportanceChart
                features={features}
                topCount={topCount}
            />

            {/* Interpretation */}

            {summary.topFeature &&
                summary.totalImportance > 0 && (

                    <section className="rounded-xl border border-blue-200 bg-blue-50 p-5">

                        <div className="flex items-start gap-3">

                            <Info className="h-5 w-5 shrink-0 text-blue-600" />

                            <div>

                                <h2 className="font-semibold text-blue-900">

                                    Global Importance Interpretation

                                </h2>

                                <p className="mt-2 text-sm leading-relaxed text-blue-800">

                                    {topFeatureName}
                                    {' '}({summary.topFeature.feature})
                                    {' '}has the highest mean absolute SHAP
                                    value across this analyzed dataset.

                                </p>

                                <p className="mt-2 text-sm leading-relaxed text-blue-800">

                                    Its mean absolute SHAP value is{' '}

                                    <strong>

                                        {summary.topFeature
                                            .mean_absolute_shap.toFixed(6)}

                                    </strong>.

                                    The top three features account for{' '}

                                    <strong>

                                        {displayPercentage(
                                            summary.topThreeImportanceShare,
                                        )}

                                    </strong>

                                    {' '}of aggregate mean absolute SHAP
                                    importance.

                                </p>

                                <p className="mt-3 text-sm leading-relaxed text-blue-800">

                                    These values identify influential
                                    model inputs, not causal defect
                                    mechanisms. Individual explanations
                                    are required to determine the direction
                                    of feature contributions for a particular
                                    component.

                                </p>

                            </div>

                        </div>

                    </section>

                )}

            <GlobalImportanceTable features={features} />

            <GlobalImportanceMetadata result={result} />

            <div className="flex flex-wrap gap-3">

                <Link
                    to={`/analyses/${result.analysis_id}/rankings`}
                    className="rounded-lg bg-blue-600 px-4 py-3 text-sm font-medium text-white hover:bg-blue-700"
                >

                    Explore Risk Prioritization

                </Link>

                <Link
                    to={`/analyses/${result.analysis_id}`}
                    className="rounded-lg border border-slate-300 bg-white px-4 py-3 text-sm font-medium text-slate-700 hover:bg-slate-50"
                >

                    View Prediction Results

                </Link>

            </div>

            <p className="text-xs leading-relaxed text-slate-500">

                Global feature importance describes model
                behavior on the selected dataset. It does not
                establish generalization to unseen software
                projects or prove that changing a software
                metric will reduce actual defects.

            </p>

        </div>
    )
}