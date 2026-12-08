import {
    ResponsiveContainer,
    PieChart,
    Pie,
    Tooltip,
    Legend,
} from 'recharts'

import type {
    AnalysisResponse,
} from '../../types/analysis'

interface PredictionDistributionChartProps {
    analysis: AnalysisResponse
}

export default function PredictionDistributionChart({
                                                        analysis,
                                                    }: PredictionDistributionChartProps) {

    const data = [
        {
            name: 'Defective',
            value: analysis.predicted_defective ?? 0,
            fill: '#dc2626',
        },
        {
            name: 'Non-defective',
            value: analysis.predicted_non_defective ?? 0,
            fill: '#059669',
        },
    ]

    return (
        <section className="min-w-0 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <h2 className="text-lg font-semibold text-slate-900">
                Prediction Distribution
            </h2>

            <p className="mt-1 text-sm text-slate-500">
                Predicted defect classifications.
            </p>

            <div className="mt-5 h-72 w-full">

                <ResponsiveContainer width="100%" height="100%">

                    <PieChart>

                        <Pie
                            data={data}
                            dataKey="value"
                            nameKey="name"
                            cx="50%"
                            cy="45%"
                            innerRadius="48%"
                            outerRadius="75%"
                            paddingAngle={2}
                            stroke="none"
                        />

                        <Tooltip />

                        <Legend />

                    </PieChart>

                </ResponsiveContainer>

            </div>

            <p className="text-center text-xs text-slate-500">
                Total components: {analysis.total_components}
            </p>

        </section>
    )
}