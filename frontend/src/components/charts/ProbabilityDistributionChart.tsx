import {
    ResponsiveContainer,
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
} from 'recharts'

import type {
    PredictionResponse,
} from '../../types/analysis'

import {
    calculateProbabilityDistribution,
} from '../../utils/distribution'

import { formatPercentage } from '../../utils/format'

interface ProbabilityDistributionChartProps {
    predictions: PredictionResponse[]
    threshold: number
}

export default function ProbabilityDistributionChart({
                                                         predictions,
                                                         threshold,
                                                     }: ProbabilityDistributionChartProps) {

    const data =
        calculateProbabilityDistribution(predictions)

    return (
        <section className="min-w-0 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <h2 className="text-lg font-semibold text-slate-900">
                Defect Probability Distribution
            </h2>

            <p className="mt-1 text-sm text-slate-500">
                Number of components within each probability range.
            </p>

            <div className="mt-5 h-72 w-full">

                <ResponsiveContainer width="100%" height="100%">

                    <BarChart
                        data={data}
                        margin={{
                            top: 10,
                            right: 10,
                            bottom: 35,
                            left: 0,
                        }}
                    >

                        <CartesianGrid
                            strokeDasharray="3 3"
                            vertical={false}
                            stroke="#e2e8f0"
                        />

                        <XAxis
                            dataKey="range"
                            tick={{ fontSize: 10 }}
                            angle={-35}
                            textAnchor="end"
                            interval={0}
                            height={50}
                        />

                        <YAxis
                            allowDecimals={false}
                            tick={{ fontSize: 11 }}
                        />

                        <Tooltip />

                        <Bar
                            dataKey="count"
                            name="Components"
                            fill="#2563eb"
                            radius={[5, 5, 0, 0]}
                        />

                    </BarChart>

                </ResponsiveContainer>

            </div>

            <p className="text-xs text-slate-500">
                Registered classification threshold:{' '}
                {formatPercentage(threshold)}
            </p>

        </section>
    )
}