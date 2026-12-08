import type { PredictionResponse } from '../types/analysis'

export interface EvaluationMetrics {
    total: number
    labeled: number
    unlabeled: number

    tp: number
    tn: number
    fp: number
    fn: number

    accuracy: number | null
    precision: number | null
    recall: number | null
    f1Score: number | null
    specificity: number | null
}

function safeDivide(
    numerator: number,
    denominator: number,
): number | null {
    return denominator === 0
        ? null
        : numerator / denominator
}

export function calculateEvaluation(
    predictions: PredictionResponse[],
): EvaluationMetrics {

    let tp = 0
    let tn = 0
    let fp = 0
    let fn = 0
    let unlabeled = 0

    for (const prediction of predictions) {

        const actual = prediction.actual_defect_label
        const predicted = prediction.predicted_defect

        if (actual === null) {
            unlabeled++
            continue
        }

        if (actual === 1 && predicted === 1) {
            tp++
        } else if (actual === 0 && predicted === 0) {
            tn++
        } else if (actual === 0 && predicted === 1) {
            fp++
        } else if (actual === 1 && predicted === 0) {
            fn++
        }
    }

    const labeled = tp + tn + fp + fn

    return {
        total: predictions.length,
        labeled,
        unlabeled,

        tp,
        tn,
        fp,
        fn,

        accuracy: safeDivide(tp + tn, labeled),

        precision: safeDivide(tp, tp + fp),

        recall: safeDivide(tp, tp + fn),

        f1Score: safeDivide(
            2 * tp,
            2 * tp + fp + fn,
        ),

        specificity: safeDivide(tn, tn + fp),
    }
}