import type {
    AnalysisResponse,
} from '../../types/analysis'

import {
    useAnalysisPredictions,
} from '../../hooks/useAnalyses'

import LoadingState from '../common/LoadingState'
import ErrorState from '../common/ErrorState'

import PredictionDistributionChart from '../charts/PredictionDistributionChart'

import ProbabilityDistributionChart from '../charts/ProbabilityDistributionChart'

import EvaluationPanel from './EvaluationPanel'

import PredictionTable from './PredictionTable'

interface AnalysisResultsProps {
    analysis: AnalysisResponse
}

export default function AnalysisResults({
                                            analysis,
                                        }: AnalysisResultsProps) {

    const predictionsQuery = useAnalysisPredictions(
        analysis.id,
        analysis.status === 'COMPLETED',
    )

    if (analysis.status !== 'COMPLETED') {
        return null
    }

    if (predictionsQuery.isPending) {

        return (
            <LoadingState message="Loading historical prediction results..." />
        )
    }

    if (predictionsQuery.isError) {

        return (
            <ErrorState
                error={predictionsQuery.error}
                onRetry={() => {
                    void predictionsQuery.refetch()
                }}
            />
        )
    }

    const predictions = predictionsQuery.data

    // Verify essential consistency before displaying
    // charts or calculating evaluation metrics.

    const defectiveCount = predictions.filter(
        (item) => item.predicted_defect === 1,
    ).length

    const nonDefectiveCount = predictions.filter(
        (item) => item.predicted_defect === 0,
    ).length

    const uniquePredictionIds = new Set(
        predictions.map((item) => item.id),
    )

    const uniqueComponentIds = new Set(
        predictions.map((item) => item.component_id),
    )

    const uniqueRiskRanks = new Set(
        predictions.map((item) => item.risk_rank),
    )

    const validPredictions =

        predictions.length > 0 &&

        predictions.length === analysis.total_components &&

        uniquePredictionIds.size === predictions.length &&

        uniqueComponentIds.size === predictions.length &&

        uniqueRiskRanks.size === predictions.length &&

        defectiveCount === analysis.predicted_defective &&

        nonDefectiveCount === analysis.predicted_non_defective &&

        predictions.every((item) =>

                item.analysis_id === analysis.id &&

                Number.isFinite(item.defect_probability) &&

                item.defect_probability >= 0 &&

                item.defect_probability <= 1 &&

                (
                    item.predicted_defect === 0 ||
                    item.predicted_defect === 1
                ) &&

                (
                    item.actual_defect_label === null ||
                    item.actual_defect_label === 0 ||
                    item.actual_defect_label === 1
                ) &&

                Number.isSafeInteger(item.risk_rank) &&

                item.risk_rank >= 1 &&

                item.risk_rank <= analysis.total_components &&

                item.predicted_defect === (
                    item.defect_probability >=
                    analysis.classification_threshold
                        ? 1
                        : 0
                ),
        )

    if (!validPredictions) {

        return (
            <ErrorState
                error={new Error(
                    'Stored prediction results do not match the historical analysis metadata.',
                )}
                onRetry={() => {
                    void predictionsQuery.refetch()
                }}
            />
        )
    }

    return (
        <div className="space-y-6">

            <div className="grid grid-cols-1 gap-6 xl:grid-cols-2">

                <PredictionDistributionChart
                    analysis={analysis}
                />

                <ProbabilityDistributionChart
                    predictions={predictions}
                    threshold={
                        analysis.classification_threshold
                    }
                />

            </div>

            <EvaluationPanel
                predictions={predictions}
            />

            <PredictionTable
                key={analysis.id}
                predictions={predictions}
            />

        </div>
    )
}