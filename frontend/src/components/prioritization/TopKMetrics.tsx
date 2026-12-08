import {
    Layers,
    Bug,
    Target,
    TrendingUp,
    Shuffle,
    Activity,
    Info,
} from 'lucide-react'

import StatCard from '../common/StatCard'

import type {
    PrioritizationMetrics,
} from '../../utils/prioritization'

import {
    formatPercentage,
} from '../../utils/format'

interface TopKMetricsProps {
    metrics: PrioritizationMetrics
}

function percentage(
    value: number | null,
): string {

    return value === null
        ? 'N/A'
        : formatPercentage(value)
}

export default function TopKMetrics({
                                        metrics,
                                    }: TopKMetricsProps) {

    return (

        <section className="space-y-5">

            <div>

                <h2 className="text-xl font-semibold text-slate-900">

                    Top-{metrics.selectedComponents}
                    {' '}Prioritization Results

                </h2>

                <p className="mt-1 text-sm text-slate-500">

                    Evaluation of the selected inspection budget.

                </p>

            </div>

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">

                <StatCard
                    title="Selected Components"
                    value={metrics.selectedComponents}
                    description="Highest-ranked components"
                    icon={Layers}
                    color="blue"
                />

                <StatCard
                    title="Predicted Defective in Top-K"
                    value={metrics.predictedDefectiveInTopK}
                    description="Based on the registered model threshold"
                    icon={Bug}
                    color="red"
                />

                <StatCard
                    title="Actual Defective in Top-K"
                    value={
                        metrics.actualDefectiveInTopK ?? 'N/A'
                    }
                    description="Retrospective ground-truth defect discovery"
                    icon={Target}
                    color="violet"
                />

                <StatCard
                    title="Precision@K"
                    value={percentage(metrics.precisionAtK)}
                    description="Defective fraction among selected components"
                    icon={Target}
                    color="blue"
                />

                <StatCard
                    title="Recall@K"
                    value={percentage(metrics.recallAtK)}
                    description="Fraction of all actual defective components captured"
                    icon={Activity}
                    color="emerald"
                />

                <StatCard
                    title="Lift@K"
                    value={
                        metrics.liftAtK === null
                            ? 'N/A'
                            : `${metrics.liftAtK.toFixed(2)}×`
                    }
                    description="Defect concentration relative to random inspection"
                    icon={TrendingUp}
                    color="violet"
                />

                <StatCard
                    title="Expected Random Discovery"
                    value={
                        metrics.randomExpectedDefects === null
                            ? 'N/A'
                            : metrics.randomExpectedDefects.toFixed(2)
                    }
                    description="Expected defective components under random selection"
                    icon={Shuffle}
                    color="amber"
                />

                <StatCard
                    title="Lowest Selected Probability"
                    value={percentage(
                        metrics.minimumSelectedProbability,
                    )}
                    description="Probability of the last selected risk-ranked component"
                    icon={Activity}
                    color="blue"
                />

            </div>

            {!metrics.fullyLabeled && (

                <div
                    role="status"
                    className="flex items-start gap-3 rounded-xl border border-blue-200 bg-blue-50 p-5"
                >

                    <Info className="h-5 w-5 shrink-0 text-blue-600" />

                    <div>

                        <p className="font-semibold text-blue-900">
                            Ground-truth Evaluation Unavailable
                        </p>

                        <p className="mt-2 text-sm text-blue-800">

                            Complete actual defect labels are required
                            to calculate Precision@K, Recall@K,
                            Lift@K and random discovery estimates.

                            Risk-based component selection remains
                            available.

                        </p>

                    </div>

                </div>

            )}

            {metrics.fullyLabeled &&
                metrics.totalActualDefective === 0 && (

                    <div className="rounded-lg bg-slate-100 p-4 text-sm text-slate-600">

                        The dataset contains no actual defective
                        components. Recall@K and Lift@K are undefined.

                    </div>

                )}

        </section>
    )
}