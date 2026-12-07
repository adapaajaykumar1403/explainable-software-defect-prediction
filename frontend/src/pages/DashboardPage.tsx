import {
    Brain,
    Layers,
    ChartBar,
    FolderPlus,
    Upload,
    PlayCircle,
    History,
    ChevronRight,
} from 'lucide-react'

import { Link } from 'react-router'

import PageHeader from '../components/common/PageHeader'

import StatCard from '../components/common/StatCard'

import ServiceHealth from '../components/common/ServiceHealth'

const quickActions = [
    {
        title: 'Create Project',
        description: 'Register a software project',
        path: '/projects',
        icon: FolderPlus,
    },
    {
        title: 'Upload Dataset',
        description: 'Import software metrics',
        path: '/datasets',
        icon: Upload,
    },
    {
        title: 'Run Analysis',
        description: 'Predict and prioritize defects',
        path: '/analyses/new',
        icon: PlayCircle,
    },
    {
        title: 'View History',
        description: 'Explore previous analyses',
        path: '/analyses',
        icon: History,
    },
]

export default function DashboardPage() {

    return (

        <div>

            <PageHeader
                title="Overview"
                description="Your explainable software defect prediction workspace."
            />

            <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-3">

                <StatCard
                    title="Prediction Model"
                    value="Random Forest"
                    description="Trained software defect classification model"
                    icon={Brain}
                    color="blue"
                />

                <StatCard
                    title="Software Metrics"
                    value="20 Features"
                    description="Object-oriented complexity and quality metrics"
                    icon={Layers}
                    color="violet"
                />

                <StatCard
                    title="Explainability"
                    value="SHAP"
                    description="Global and individual prediction explanations"
                    icon={ChartBar}
                    color="emerald"
                />

            </div>

            <div className="mt-6 grid grid-cols-1 gap-6 xl:grid-cols-3">

                <div className="min-w-0 xl:col-span-2">

                    <ServiceHealth />

                </div>

                <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

                    <h2 className="mb-5 text-xl font-semibold text-slate-900">
                        Quick Actions
                    </h2>

                    <div className="space-y-3">

                        {quickActions.map((action) => {

                            const Icon = action.icon

                            return (

                                <Link
                                    key={action.path}
                                    to={action.path}
                                    className="group flex items-center gap-3 rounded-lg border border-slate-200 p-3 transition-colors hover:border-blue-300 hover:bg-blue-50"
                                >

                                    <div className="rounded-lg bg-blue-50 p-2 text-blue-600">

                                        <Icon className="h-5 w-5" />

                                    </div>

                                    <div className="min-w-0 flex-1">

                                        <p className="text-sm font-semibold text-slate-700">
                                            {action.title}
                                        </p>

                                        <p className="mt-1 text-xs text-slate-400">
                                            {action.description}
                                        </p>

                                    </div>

                                    <ChevronRight className="h-4 w-4 shrink-0 text-slate-400 group-hover:text-blue-600" />

                                </Link>

                            )
                        })}

                    </div>

                </section>

            </div>

            <section className="mt-6 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <h2 className="text-lg font-semibold text-slate-900">
                    About DefectLens
                </h2>

                <p className="mt-3 leading-relaxed text-slate-600">

                    DefectLens is an explainable machine learning
                    framework designed to help software developers
                    identify high-risk software components, prioritize
                    testing efforts, and understand model predictions
                    through SHAP-based explanations.

                </p>

                <Link
                    to="/about"
                    className="mt-4 inline-flex items-center gap-2 text-sm font-medium text-blue-600 hover:text-blue-800"
                >

                    Learn about the framework

                    <ChevronRight className="h-4 w-4" />

                </Link>

            </section>

        </div>
    )
}