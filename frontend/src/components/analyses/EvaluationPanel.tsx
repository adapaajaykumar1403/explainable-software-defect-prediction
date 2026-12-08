import {
    ChartBar,
    Info,
} from 'lucide-react'

import type {
    PredictionResponse,
} from '../../types/analysis'

import {
    calculateEvaluation,
} from '../../utils/evaluation'

import {
    formatPercentage,
} from '../../utils/format'

interface EvaluationPanelProps {
    predictions: PredictionResponse[]
}

function displayMetric(
    value: number | null,
): string {
    return value === null
        ? 'N/A'
        : formatPercentage(value)
}

export default function EvaluationPanel({
                                            predictions,
                                        }: EvaluationPanelProps) {

    const result = calculateEvaluation(predictions)

    if (result.labeled === 0) {

        return (
            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <div className="flex items-start gap-3">

                    <Info className="h-6 w-6 shrink-0 text-blue-600" />

                    <div>

                        <h2 className="font-semibold text-slate-900">
                            Ground-truth Evaluation Unavailable
                        </h2>

                        <p className="mt-2 text-sm text-slate-500">
                            This dataset does not contain actual defect
                            labels. Prediction results are available,
                            but accuracy, precision, recall and other
                            supervised evaluation metrics cannot be
                            calculated.
                        </p>

                    </div>

                </div>

            </section>
        )
    }

    const metrics = [
        {
            label: 'Accuracy',
            value: result.accuracy,
        },
        {
            label: 'Precision',
            value: result.precision,
        },
        {
            label: 'Recall',
            value: result.recall,
        },
        {
            label: 'F1-score',
            value: result.f1Score,
        },
        {
            label: 'Specificity',
            value: result.specificity,
        },
    ]

    return (
        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

            <div className="flex items-center gap-3">

                <ChartBar className="h-6 w-6 text-blue-600" />

                <h2 className="text-lg font-semibold text-slate-900">
                    Dataset Evaluation
                </h2>

            </div>

            <p className="mt-2 text-sm text-slate-500">

                Evaluated {result.labeled} of {result.total}
                {' '}components with actual defect labels.

            </p>

            <div className="mt-5 grid grid-cols-2 gap-4 lg:grid-cols-5">

                {metrics.map((metric) => (

                    <div
                        key={metric.label}
                        className="rounded-lg border border-slate-200 bg-slate-50 p-4"
                    >

                        <p className="text-xs font-medium text-slate-500">
                            {metric.label}
                        </p>

                        <p className="mt-2 text-xl font-bold text-slate-900">
                            {displayMetric(metric.value)}
                        </p>

                    </div>

                ))}

            </div>

            <div className="mt-8">

                <h3 className="text-base font-semibold text-slate-800">
                    Confusion Matrix
                </h3>

                <div className="mt-4 overflow-x-auto">

                    <table className="w-full min-w-80 border-separate border-spacing-2 text-center text-sm">

                        <thead>

                        <tr>
                            <th scope="col" />
                            <th scope="col" colSpan={2}>
                                Predicted Label
                            </th>
                        </tr>

                        <tr>
                            <th scope="col">Actual Label</th>
                            <th scope="col">Non-defective</th>
                            <th scope="col">Defective</th>
                        </tr>

                        </thead>

                        <tbody>

                        <tr>

                            <th scope="row">
                                Non-defective
                            </th>

                            <td className="rounded-lg bg-emerald-50 p-5 text-emerald-700">

                                <p className="text-2xl font-bold">
                                    {result.tn}
                                </p>

                                <p className="mt-1 text-xs">
                                    True Negative
                                </p>

                            </td>

                            <td className="rounded-lg bg-amber-50 p-5 text-amber-700">

                                <p className="text-2xl font-bold">
                                    {result.fp}
                                </p>

                                <p className="mt-1 text-xs">
                                    False Positive
                                </p>

                            </td>

                        </tr>

                        <tr>

                            <th scope="row">
                                Defective
                            </th>

                            <td className="rounded-lg bg-red-50 p-5 text-red-700">

                                <p className="text-2xl font-bold">
                                    {result.fn}
                                </p>

                                <p className="mt-1 text-xs">
                                    False Negative
                                </p>

                            </td>

                            <td className="rounded-lg bg-emerald-50 p-5 text-emerald-700">

                                <p className="text-2xl font-bold">
                                    {result.tp}
                                </p>

                                <p className="mt-1 text-xs">
                                    True Positive
                                </p>

                            </td>

                        </tr>

                        </tbody>

                    </table>

                </div>

            </div>

            <div className="mt-5 rounded-lg border border-amber-200 bg-amber-50 p-4">

                <div className="flex items-start gap-3">

                    <Info className="h-5 w-5 shrink-0 text-amber-600" />

                    <div>

                        <p className="text-sm font-semibold text-amber-900">
                            Evaluation Scope
                        </p>

                        <p className="mt-2 text-xs leading-relaxed text-amber-800">

                            These metrics describe performance on the
                            selected dataset. They are not necessarily
                            independent test-set results. If the dataset
                            contains training samples, the evaluation
                            may overestimate generalization performance.

                        </p>

                        {result.unlabeled > 0 && (

                            <p className="mt-2 text-xs text-amber-800">
                                {result.unlabeled} unlabeled components
                                were excluded from evaluation.
                            </p>

                        )}

                    </div>

                </div>

            </div>

        </section>
    )
}