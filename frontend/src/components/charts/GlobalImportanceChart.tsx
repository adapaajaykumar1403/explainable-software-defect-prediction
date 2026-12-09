import {
    ResponsiveContainer,
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    Cell,
} from 'recharts'

import type {
    GlobalFeatureImportanceItem,
} from '../../types/explanation'

import type {
    MetricFeature,
} from '../../types/metrics'

import {
    METRIC_DEFINITIONS,
} from '../../config/metrics'

interface GlobalImportanceChartProps {
    features: GlobalFeatureImportanceItem[]
    topCount: number
}

export default function GlobalImportanceChart({
                                                  features,
                                                  topCount,
                                              }: GlobalImportanceChartProps) {

    const data = features
        .slice(0, topCount)
        .map((item) => ({

            ...item,

            fullName:
            METRIC_DEFINITIONS[
                item.feature as MetricFeature
                ].name,

        }))

    const chartHeight = Math.max(
        300,
        data.length * 35 + 50,
    )

    return (

        <section className="min-w-0 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <h2 className="text-lg font-semibold text-slate-900">
                Global SHAP Feature Importance
            </h2>

            <p className="mt-2 text-sm text-slate-500">
                Showing the top {data.length} software metrics
                ranked by mean absolute SHAP value.
            </p>

            <div
                className="mt-6 w-full"
                style={{ height: chartHeight }}
            >

                <ResponsiveContainer
                    width="100%"
                    height="100%"
                >

                    <BarChart
                        data={data}
                        layout="vertical"
                        margin={{
                            top: 10,
                            right: 25,
                            bottom: 30,
                            left: 5,
                        }}
                    >

                        <CartesianGrid
                            strokeDasharray="3 3"
                            horizontal={false}
                            stroke="#e2e8f0"
                        />

                        <XAxis
                            type="number"
                            domain={[0, 'auto']}
                            tick={{ fontSize: 11 }}
                            tickFormatter={(value) =>
                                Number(value).toFixed(3)
                            }
                            label={{
                                value: 'Mean Absolute SHAP Value',
                                position: 'insideBottom',
                                offset: -15,
                                fontSize: 12,
                            }}
                        />

                        <YAxis
                            type="category"
                            dataKey="feature"
                            width={65}
                            interval={0}
                            tick={{ fontSize: 12 }}
                        />

                        <Tooltip
                            formatter={(value) =>
                                Number(value).toFixed(6)
                            }
                            labelFormatter={(label) => {

                                const feature = String(label)

                                const definition =
                                    METRIC_DEFINITIONS[
                                        feature as MetricFeature
                                        ]

                                return definition
                                    ? `${feature} — ${definition.name}`
                                    : feature

                            }}
                        />

                        <Bar
                            dataKey="mean_absolute_shap"
                            name="Mean Absolute SHAP"
                            radius={[0, 5, 5, 0]}
                            maxBarSize={25}
                            isAnimationActive={false}
                        >

                            {data.map((item) => (

                                <Cell
                                    key={item.feature}
                                    fill={
                                        item.rank === 1
                                            ? '#1d4ed8'
                                            : item.rank <= 3
                                                ? '#2563eb'
                                                : '#60a5fa'
                                    }
                                />

                            ))}

                        </Bar>

                    </BarChart>

                </ResponsiveContainer>

            </div>

            <p className="mt-4 text-xs leading-relaxed text-slate-500">

                Larger values indicate greater average
                contribution magnitude. These values do not
                indicate whether a feature increases or
                decreases individual defect predictions.

            </p>

        </section>
    )
}