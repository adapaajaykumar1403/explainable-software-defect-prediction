import {
    Brain,
    Database,
    Server,
    Monitor,
} from 'lucide-react'

import PageHeader from '../components/common/PageHeader'

const technologies = [
    {
        name: 'React + TypeScript',
        role: 'Interactive frontend dashboard',
        icon: Monitor,
    },
    {
        name: 'Spring Boot',
        role: 'REST APIs and application business logic',
        icon: Server,
    },
    {
        name: 'FastAPI + Random Forest + SHAP',
        role: 'ML prediction and explainability',
        icon: Brain,
    },
    {
        name: 'MySQL',
        role: 'Persistent analysis and explanation storage',
        icon: Database,
    },
]

export default function AboutPage() {

    return (

        <div>

            <PageHeader
                title="About the Framework"
                description="Research objectives and system architecture."
            />

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">

                <div className="mb-5 inline-flex rounded-xl bg-blue-50 p-4">

                    <Brain className="h-10 w-10 text-blue-600" />

                </div>

                <h2 className="text-2xl font-bold leading-relaxed text-slate-900">

                    An Explainable Machine Learning Framework
                    for Predicting and Prioritizing Software
                    Defects in Open-Source Java Projects

                </h2>

                <p className="mt-4 leading-relaxed text-slate-600">

                    DefectLens combines machine learning,
                    software engineering metrics and explainable
                    artificial intelligence to support software
                    quality assurance and defect-oriented
                    testing decisions.

                </p>

                <h3 className="mt-8 text-lg font-semibold text-slate-900">
                    Research Objectives
                </h3>

                <ul className="mt-4 list-disc space-y-3 pl-5 leading-relaxed text-slate-600">

                    <li>
                        Predict defect-prone software components
                        using object-oriented software metrics.
                    </li>

                    <li>
                        Prioritize components using predicted
                        defect probabilities.
                    </li>

                    <li>
                        Explain individual predictions using
                        SHAP feature contributions.
                    </li>

                    <li>
                        Identify globally influential software
                        metrics using mean absolute SHAP values.
                    </li>

                    <li>
                        Preserve historical predictions and
                        explanations for reproducible analysis.
                    </li>

                </ul>

                <h3 className="mt-8 text-lg font-semibold text-slate-900">
                    Technology Architecture
                </h3>

                <div className="mt-4 grid grid-cols-1 gap-4 md:grid-cols-2">

                    {technologies.map((technology) => {

                        const Icon = technology.icon

                        return (

                            <div
                                key={technology.name}
                                className="rounded-xl border border-slate-200 p-5"
                            >

                                <Icon className="mb-3 h-7 w-7 text-blue-600" />

                                <h4 className="font-semibold text-slate-800">
                                    {technology.name}
                                </h4>

                                <p className="mt-2 text-sm text-slate-500">
                                    {technology.role}
                                </p>

                            </div>

                        )
                    })}

                </div>

                <div className="mt-8 border-t border-slate-200 pt-6">

                    <p className="font-semibold text-slate-800">
                        M.Tech — Software Engineering
                    </p>

                    <p className="mt-1 text-sm text-slate-500">
                        Jawaharlal Nehru Technological University Hyderabad
                    </p>

                    <p className="mt-1 text-sm text-slate-500">
                        Academic Research Project
                    </p>

                </div>

            </section>

        </div>
    )
}