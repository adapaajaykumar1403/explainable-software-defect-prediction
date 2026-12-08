import {
    Layers,
    Bug,
    ShieldCheck,
    Activity,
} from 'lucide-react'

import StatCard from '../common/StatCard'

import type {
    AnalysisResponse,
} from '../../types/analysis'

import {
    formatPercentage,
} from '../../utils/format'

interface AnalysisSummaryProps {
    analysis: AnalysisResponse
}

export default function AnalysisSummary({
                                            analysis,
                                        }: AnalysisSummaryProps) {

    const defectRate =
        analysis.status === 'COMPLETED' &&
        analysis.predicted_defective !== null &&
        analysis.total_components > 0

            ? analysis.predicted_defective /
            analysis.total_components

            : null

    return (

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">

            <StatCard
                title="Total Components"
                value={analysis.total_components}
                icon={Layers}
                color="blue"
            />

            <StatCard
                title="Predicted Defective"
                value={analysis.predicted_defective ?? '—'}
                icon={Bug}
                color="red"
            />

            <StatCard
                title="Predicted Non-defective"
                value={analysis.predicted_non_defective ?? '—'}
                icon={ShieldCheck}
                color="emerald"
            />

            <StatCard
                title="Predicted Defect Rate"
                value={
                    defectRate === null
                        ? '—'
                        : formatPercentage(defectRate)
                }
                icon={Activity}
                color="amber"
            />

        </div>
    )
}