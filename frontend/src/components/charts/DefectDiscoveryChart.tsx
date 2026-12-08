import {
    ResponsiveContainer,
    LineChart,
    Line,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    Legend,
    ReferenceLine,
} from 'recharts'

import { Info } from 'lucide-react'

import type {
    DiscoveryPoint,
    PrioritizationMetrics,
} from '../../utils/prioritization'

interface DefectDiscoveryChartProps {
    points: DiscoveryPoint[]
    metrics: PrioritizationMetrics
}

export default function DefectDiscoveryChart({
                                                 points,
                                                 metrics,
                                             }: DefectDiscoveryChartProps) {

    if (points.length === 0) {

        return (

            <section className="rounded-xl border border-slate-200 bg-white p-6">

                <div className="flex items-start gap-3">

                    <Info className="h-6 w-6 shrink-0 text-blue-600" />

                    <div>

                        <h2 className="font-semibold text-slate-900">
                            Discovery Curve Unavailable
                        </h2>

                        <p className="mt-2 text-sm text-slate-500">

                            Complete ground-truth labels and at least
                            one actual defective component are
                            required to calculate cumulative
                            defect discovery.

                        </p>

                    </div>

                </div>

            </section>

        )
    }

    const budgetPosition =
        metrics.actualBudget * 100

    return (

        <section className="min-w-0 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <h2 className="text-lg font-semibold text-slate-900">

                Cumulative Defect Discovery

            </h2>

            <p className="mt-2 text-sm text-slate-500">

                Compare the historical model ranking with
                random and theoretically ideal inspection.

            </p>

            <div className="mt-6 h-96 w-full">

                <ResponsiveContainer
                    width="100%"
                    height="100%"
                >

                    <LineChart
                        data={points}
                        margin={{
                            top: 15,
                            right: 20,
                            bottom: 25,
                            left: 5,
                        }}
                    >

                        <CartesianGrid
                            strokeDasharray="3 3"
                            stroke="#e2e8f0"
                        />

                        <XAxis
                            type="number"
                            dataKey="effortPercent"
                            domain={[0, 100]}
                            ticks={[0, 20, 40, 60, 80, 100]}
                            tickFormatter={(value) => `${value}%`}
                            tick={{ fontSize: 11 }}
                            label={{
                                value: 'Components inspected (%)',
                                position: 'insideBottom',
                                offset: -15,
                                fontSize: 12,
                            }}
                        />

                        <YAxis
                            type="number"
                            domain={[0, 100]}
                            ticks={[0, 20, 40, 60, 80, 100]}
                            tickFormatter={(value) => `${value}%`}
                            tick={{ fontSize: 11 }}
                        />

                        <Tooltip
                            labelFormatter={(value) =>
                                `${Number(value).toFixed(2)}% inspected`
                            }
                        />

                        <Legend verticalAlign="top" />

                        <Line
                            type="linear"
                            dataKey="modelRecall"
                            name="Model Prioritization (%)"
                            stroke="#2563eb"
                            strokeWidth={3}
                            dot={false}
                            isAnimationActive={false}
                        />

                        <Line
                            type="linear"
                            dataKey="randomRecall"
                            name="Random Expectation (%)"
                            stroke="#94a3b8"
                            strokeDasharray="6 4"
                            strokeWidth={2}
                            dot={false}
                            isAnimationActive={false}
                        />

                        <Line
                            type="linear"
                            dataKey="idealRecall"
                            name="Ideal Prioritization (%)"
                            stroke="#059669"
                            strokeDasharray="5 4"
                            strokeWidth={2}
                            dot={false}
                            isAnimationActive={false}
                        />

                        <ReferenceLine
                            x={budgetPosition}
                            stroke="#d97706"
                            strokeDasharray="4 4"
                            label={{
                                value: `${metrics.requestedBudget}% budget`,
                                position: 'insideTopRight',
                                fontSize: 11,
                                fill: '#b45309',
                            }}
                        />

                    </LineChart>

                </ResponsiveContainer>

            </div>

            <div className="mt-5 space-y-2 rounded-lg bg-slate-50 p-4 text-xs leading-relaxed text-slate-600">

                <p>
                    <strong>Model:</strong> Actual defects captured
                    using persisted risk ranks.
                </p>

                <p>
                    <strong>Random:</strong> Expected discovery
                    when components are inspected uniformly at random.
                </p>

                <p>
                    <strong>Ideal:</strong> Theoretical upper bound
                    when actual defective components are inspected first.
                </p>

                <p>
                    The vertical marker represents the current
                    inspection budget after rounding to a whole
                    number of components.
                </p>

            </div>

        </section>
    )
}