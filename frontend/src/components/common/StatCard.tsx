import type { LucideIcon } from 'lucide-react'

type StatCardColor =
    | 'blue'
    | 'violet'
    | 'emerald'
    | 'red'
    | 'amber'

interface StatCardProps {
    title: string
    value: string | number
    description?: string
    icon: LucideIcon
    color?: StatCardColor
}

const colorStyles: Record<StatCardColor, string> = {

    blue: 'bg-blue-50 text-blue-600',

    violet: 'bg-violet-50 text-violet-600',

    emerald: 'bg-emerald-50 text-emerald-600',

    red: 'bg-red-50 text-red-600',

    amber: 'bg-amber-50 text-amber-600',
}

export default function StatCard({
                                     title,
                                     value,
                                     description,
                                     icon: Icon,
                                     color = 'blue',
                                 }: StatCardProps) {

    return (

        <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            <div className={`mb-4 inline-flex rounded-xl p-3 ${colorStyles[color]}`}>

                <Icon className="h-6 w-6" />

            </div>

            <p className="text-sm font-medium text-slate-500">
                {title}
            </p>

            <p className="mt-2 break-words text-2xl font-bold tracking-tight text-slate-900">
                {value}
            </p>

            {description && (

                <p className="mt-2 text-xs leading-relaxed text-slate-400">
                    {description}
                </p>

            )}

        </div>
    )
}