import { useMemo, useState } from 'react'

import { Info } from 'lucide-react'

import type {
    AnalysisResponse,
    PredictionResponse,
} from '../../types/analysis'

import {
    calculateTopK,
    calculateDiscoveryCurve,
} from '../../utils/prioritization'

import TestingBudget from './TestingBudget'

import TopKMetrics from './TopKMetrics'

import BudgetComparisonTable from './BudgetComparisonTable'

import RiskRankingTable from './RiskRankingTable'

import DefectDiscoveryChart from '../charts/DefectDiscoveryChart'

interface PrioritizationDashboardProps {
    analysis: AnalysisResponse
    rankings: PredictionResponse[]
}

export default function PrioritizationDashboard({
                                                    analysis,
                                                    rankings,
                                                }: PrioritizationDashboardProps) {

    const [budget, setBudget] = useState(20)

    const metrics = useMemo(

        () => calculateTopK(rankings, budget),

        [rankings, budget],

    )

    const discoveryPoints = useMemo(

        () => calculateDiscoveryCurve(rankings),

        [rankings],

    )

    return (

        <div className="space-y-6">

            <TestingBudget
                budget={budget}
                onBudgetChange={setBudget}
                metrics={metrics}
            />

            <TopKMetrics metrics={metrics} />

            <DefectDiscoveryChart
                points={discoveryPoints}
                metrics={metrics}
            />

            <BudgetComparisonTable
                rankings={rankings}
            />

            <RiskRankingTable
                rankings={rankings}
                selectedCount={metrics.selectedComponents}
            />

            <section className="rounded-xl border border-amber-200 bg-amber-50 p-5">

                <div className="flex items-start gap-3">

                    <Info className="h-5 w-5 shrink-0 text-amber-600" />

                    <div>

                        <h3 className="font-semibold text-amber-900">

                            Prioritization Evaluation Scope

                        </h3>

                        <p className="mt-2 text-sm leading-relaxed text-amber-800">

                            These results describe retrospective
                            defect discovery on {analysis.dataset_name}
                            {' '}using the persisted ranking produced
                            by {analysis.model_name}
                            {' v'}{analysis.model_version}.

                            They do not necessarily represent
                            independent test-set performance or
                            actual future defect discovery.

                        </p>

                        <p className="mt-2 text-xs leading-relaxed text-amber-800">

                            Inspection effort is measured by component
                            count. Components may require different
                            amounts of testing effort in practice.

                            The random baseline is an expected-value
                            reference rather than a simulated
                            random experiment.

                        </p>

                    </div>

                </div>

            </section>

        </div>
    )
}