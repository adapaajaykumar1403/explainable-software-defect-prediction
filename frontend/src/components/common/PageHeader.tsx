import type { ReactNode } from 'react'

interface PageHeaderProps {
    title: string
    description?: string
    actions?: ReactNode
}

export default function PageHeader({
                                       title,
                                       description,
                                       actions,
                                   }: PageHeaderProps) {

    return (

        <div className="mb-8 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">

            <div>

                <h1 className="text-3xl font-bold tracking-tight text-slate-900">
                    {title}
                </h1>

                {description && (

                    <p className="mt-2 text-sm leading-relaxed text-slate-500 sm:text-base">
                        {description}
                    </p>

                )}

            </div>

            {actions && (

                <div className="flex shrink-0 items-center gap-3">
                    {actions}
                </div>

            )}

        </div>
    )
}