import { Target } from 'lucide-react'

import type {
    PrioritizationMetrics,
} from '../../utils/prioritization'

import {
    formatNumber,
    formatPercentage,
} from '../../utils/format'

interface TestingBudgetProps {
    budget: number
    onBudgetChange: (budget: number) => void
    metrics: PrioritizationMetrics
}

const presets = [10, 20, 30, 40, 50, 100]

export default function TestingBudget({
                                          budget,
                                          onBudgetChange,
                                          metrics,
                                      }: TestingBudgetProps) {

    return (

        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

            <div className="flex items-center gap-3">

                <Target className="h-6 w-6 text-blue-600" />

                <h2 className="text-lg font-semibold text-slate-900">
                    Testing Budget
                </h2>

            </div>

            <p className="mt-2 text-sm text-slate-500">
                Select the proportion of highest-ranked
                components to inspect.
            </p>

            <div className="mt-6 flex items-center justify-between gap-3">

                <label
                    htmlFor="testing-budget"
                    className="text-sm font-medium text-slate-700"
                >
                    Component Inspection Budget
                </label>

                <span className="text-3xl font-bold text-blue-600">
          {budget}%
        </span>

            </div>

            <input
                id="testing-budget"
                type="range"
                min={1}
                max={100}
                step={1}
                value={budget}
                onChange={(event) =>
                    onBudgetChange(Number(event.target.value))
                }
                className="mt-4 w-full accent-blue-600"
            />

            <div className="mt-2 flex justify-between text-xs text-slate-400">

                <span>1%</span>
                <span>50%</span>
                <span>100%</span>

            </div>

            <div className="mt-5 flex flex-wrap gap-2">

                {presets.map((preset) => (

                    <button
                        key={preset}
                        type="button"
                        aria-pressed={budget === preset}
                        onClick={() => onBudgetChange(preset)}
                        className={
                            budget === preset

                                ? 'rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white'

                                : 'rounded-lg border border-slate-200 bg-white px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-50'
                        }
                    >

                        {preset}%

                    </button>

                ))}

            </div>

            <div className="mt-6 rounded-lg bg-slate-50 p-5">

                <p className="text-sm text-slate-600">

                    Inspect the top{' '}

                    <strong className="text-slate-900">
                        {formatNumber(metrics.selectedComponents)}
                    </strong>

                    {' '}of{' '}

                    <strong className="text-slate-900">
                        {formatNumber(metrics.totalComponents)}
                    </strong>

                    {' '}software components.

                </p>

                <div className="mt-4 h-3 overflow-hidden rounded-full bg-slate-200">

                    <div
                        className="h-full rounded-full bg-blue-600 transition-all"
                        style={{
                            width: formatPercentage(
                                metrics.actualBudget,
                            ),
                        }}
                    />

                </div>

                <div className="mt-3 flex flex-wrap justify-between gap-2 text-xs text-slate-500">

          <span>
            Actual selection:
              {' '}
              {formatPercentage(metrics.actualBudget)}
          </span>

                    <span>
            {metrics.remainingComponents}
                        {' '}components remaining
          </span>

                </div>

            </div>

            <p className="mt-4 text-xs leading-relaxed text-slate-500">

                Budget is measured by component count,
                not by lines of code or testing duration.
                Changing the budget does not execute the
                ML model or modify stored predictions.

            </p>

        </section>
    )
}