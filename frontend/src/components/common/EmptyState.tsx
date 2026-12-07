import type { ReactNode } from 'react'

import type { LucideIcon } from 'lucide-react'

interface EmptyStateProps {
    title: string
    description: string
    icon: LucideIcon
    action?: ReactNode
}

export default function EmptyState({
                                       title,
                                       description,
                                       icon: Icon,
                                       action,
                                   }: EmptyStateProps) {

    return (

        <section className="flex min-h-64 flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-white p-8 text-center">

            <div className="rounded-full bg-slate-100 p-4">

                <Icon className="h-8 w-8 text-slate-500" />

            </div>

            <h3 className="mt-4 text-lg font-semibold text-slate-800">
                {title}
            </h3>

            <p className="mt-2 max-w-md text-sm leading-relaxed text-slate-500">
                {description}
            </p>

            {action && (

                <div className="mt-5">
                    {action}
                </div>

            )}

        </section>

    )
}