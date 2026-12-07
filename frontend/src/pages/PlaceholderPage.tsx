
import { Construction, ArrowLeft } from 'lucide-react'

import { Link } from 'react-router'

import PageHeader from '../components/common/PageHeader'

interface PlaceholderPageProps {
    title: string
    description: string
    phase: string
}

export default function PlaceholderPage({
                                            title,
                                            description,
                                            phase,
                                        }: PlaceholderPageProps) {

    return (

        <div>

            <PageHeader
                title={title}
                description={description}
            />

            <section className="flex min-h-100 flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-white p-8 text-center">

                <div className="mb-5 rounded-full bg-amber-50 p-5">

                    <Construction className="h-10 w-10 text-amber-500" />

                </div>

                <h2 className="text-xl font-semibold text-slate-800">
                    Module Under Development
                </h2>

                <p className="mt-3 max-w-md text-sm leading-relaxed text-slate-500">

                    This module will be implemented during
                    Phase {phase} of the DefectLens frontend
                    development roadmap.

                </p>

                <Link
                    to="/"
                    className="mt-6 inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white transition-colors hover:bg-blue-700"
                >

                    <ArrowLeft className="h-4 w-4" />

                    Back to Overview

                </Link>

            </section>

        </div>
    )
}