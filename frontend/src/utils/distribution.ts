import type { PredictionResponse } from '../types/analysis'

export interface ProbabilityBin {
    range: string
    count: number
}

export function calculateProbabilityDistribution(
    predictions: PredictionResponse[],
): ProbabilityBin[] {

    const bins: ProbabilityBin[] = Array.from(
        { length: 10 },
        (_, index) => ({
            range: `${index * 10}–${(index + 1) * 10}%`,
            count: 0,
        }),
    )

    for (const prediction of predictions) {

        const probability = prediction.defect_probability

        if (
            !Number.isFinite(probability) ||
            probability < 0 ||
            probability > 1
        ) {
            throw new Error('Invalid defect probability.')
        }

        const index = Math.min(
            9,
            Math.floor(probability * 10),
        )

        bins[index].count++
    }

    return bins
}