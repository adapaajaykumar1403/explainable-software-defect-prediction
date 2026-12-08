import type {
    AnalysisResponse,
    PredictionResponse,
} from '../types/analysis'

export interface PrioritizationMetrics {
    totalComponents: number
    selectedComponents: number
    remainingComponents: number

    requestedBudget: number
    actualBudget: number

    predictedDefectiveInTopK: number

    totalActualDefective: number | null
    actualDefectiveInTopK: number | null

    precisionAtK: number | null
    recallAtK: number | null

    randomExpectedDefects: number | null
    liftAtK: number | null

    minimumSelectedProbability: number | null

    fullyLabeled: boolean
}

export interface DiscoveryPoint {
    inspectedComponents: number
    effortPercent: number
    discoveredDefects: number
    modelRecall: number
    randomRecall: number
    idealRecall: number
}

function safeDivide(
    numerator: number,
    denominator: number,
): number | null {
    return denominator === 0
        ? null
        : numerator / denominator
}

export function validateRankings(
    rankings: PredictionResponse[],
    analysis: AnalysisResponse,
): boolean {

    if (
        !Array.isArray(rankings) ||
        analysis.status !== 'COMPLETED' ||
        !Number.isFinite(analysis.classification_threshold) ||
        analysis.classification_threshold < 0 ||
        analysis.classification_threshold > 1 ||
        rankings.length === 0 ||
        rankings.length !== analysis.total_components
    ) {
        return false
    }

    const predictionIds = new Set<number>()
    const componentIds = new Set<number>()

    let defectiveCount = 0
    let previousProbability = Infinity

    for (let index = 0; index < rankings.length; index++) {

        const prediction = rankings[index]

        if (
            !prediction ||
            prediction.analysis_id !== analysis.id ||

            !Number.isSafeInteger(prediction.id) ||
            prediction.id <= 0 ||

            !Number.isSafeInteger(prediction.component_id) ||
            prediction.component_id <= 0 ||

            predictionIds.has(prediction.id) ||
            componentIds.has(prediction.component_id) ||

            typeof prediction.component !== 'string' ||
            !prediction.component.trim() ||

            prediction.risk_rank !== index + 1 ||

            !Number.isFinite(prediction.defect_probability) ||
            prediction.defect_probability < 0 ||
            prediction.defect_probability > 1 ||

            prediction.defect_probability > previousProbability ||

            (
                prediction.actual_defect_label !== null &&
                prediction.actual_defect_label !== 0 &&
                prediction.actual_defect_label !== 1
            ) ||

            prediction.predicted_defect !== (
                prediction.defect_probability >=
                analysis.classification_threshold
                    ? 1
                    : 0
            )
        ) {
            return false
        }

        predictionIds.add(prediction.id)
        componentIds.add(prediction.component_id)

        previousProbability =
            prediction.defect_probability

        if (prediction.predicted_defect === 1) {
            defectiveCount++
        }
    }

    return (
        defectiveCount === analysis.predicted_defective &&
        rankings.length - defectiveCount ===
        analysis.predicted_non_defective
    )
}

export function calculateTopK(
    rankings: PredictionResponse[],
    budgetPercent: number,
): PrioritizationMetrics {

    if (
        !Number.isFinite(budgetPercent) ||
        budgetPercent < 0 ||
        budgetPercent > 100
    ) {
        throw new Error(
            'Testing budget must be between 0 and 100.',
        )
    }

    const totalComponents = rankings.length

    const selectedComponents = Math.min(
        totalComponents,
        Math.ceil(
            totalComponents * budgetPercent / 100,
        ),
    )

    const selected = rankings.slice(
        0,
        selectedComponents,
    )

    const predictedDefectiveInTopK = selected.filter(
        (item) => item.predicted_defect === 1,
    ).length

    const fullyLabeled =
        totalComponents > 0 &&
        rankings.every(
            (item) =>
                item.actual_defect_label === 0 ||
                item.actual_defect_label === 1,
        )

    const totalActualDefective = fullyLabeled
        ? rankings.filter(
            (item) => item.actual_defect_label === 1,
        ).length
        : null

    const actualDefectiveInTopK = fullyLabeled
        ? selected.filter(
            (item) => item.actual_defect_label === 1,
        ).length
        : null

    const precisionAtK =
        actualDefectiveInTopK === null
            ? null
            : safeDivide(
                actualDefectiveInTopK,
                selectedComponents,
            )

    const recallAtK =
        actualDefectiveInTopK === null ||
        totalActualDefective === null
            ? null
            : safeDivide(
                actualDefectiveInTopK,
                totalActualDefective,
            )

    const prevalence =
        totalActualDefective === null
            ? null
            : safeDivide(
                totalActualDefective,
                totalComponents,
            )

    const randomExpectedDefects =
        prevalence === null
            ? null
            : selectedComponents * prevalence

    const liftAtK =
        precisionAtK === null ||
        prevalence === null
            ? null
            : safeDivide(
                precisionAtK,
                prevalence,
            )

    return {

        totalComponents,

        selectedComponents,

        remainingComponents:
            totalComponents - selectedComponents,

        requestedBudget: budgetPercent,

        actualBudget:
            safeDivide(
                selectedComponents,
                totalComponents,
            ) ?? 0,

        predictedDefectiveInTopK,

        totalActualDefective,

        actualDefectiveInTopK,

        precisionAtK,

        recallAtK,

        randomExpectedDefects,

        liftAtK,

        minimumSelectedProbability:
            selectedComponents === 0
                ? null
                : selected[selectedComponents - 1]
                    .defect_probability,

        fullyLabeled,
    }
}

export function calculateDiscoveryCurve(
    rankings: PredictionResponse[],
): DiscoveryPoint[] {

    const total = rankings.length

    if (
        total === 0 ||
        rankings.some(
            (item) =>
                item.actual_defect_label !== 0 &&
                item.actual_defect_label !== 1,
        )
    ) {
        return []
    }

    const totalDefective = rankings.filter(
        (item) => item.actual_defect_label === 1,
    ).length

    if (totalDefective === 0) {
        return []
    }

    const points: DiscoveryPoint[] = [

        {
            inspectedComponents: 0,
            effortPercent: 0,
            discoveredDefects: 0,
            modelRecall: 0,
            randomRecall: 0,
            idealRecall: 0,
        },

    ]

    let discoveredDefects = 0

    for (let index = 0; index < total; index++) {

        if (
            rankings[index].actual_defect_label === 1
        ) {
            discoveredDefects++
        }

        const inspected = index + 1

        const effortPercent =
            inspected / total * 100

        points.push({

            inspectedComponents: inspected,

            effortPercent,

            discoveredDefects,

            modelRecall:
                discoveredDefects /
                totalDefective * 100,

            randomRecall: effortPercent,

            idealRecall:
                Math.min(inspected, totalDefective) /
                totalDefective * 100,

        })
    }

    return points
}