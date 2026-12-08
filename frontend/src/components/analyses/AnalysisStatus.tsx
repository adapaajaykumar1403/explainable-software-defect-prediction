import {
    CheckCircle,
    XCircle,
    LoaderCircle,
} from 'lucide-react'

import type {
    AnalysisStatus as Status,
} from '../../types/analysis'

interface AnalysisStatusProps {
    status: Status
}

const configuration = {

    COMPLETED: {
        label: 'Completed',
        icon: CheckCircle,
        style: 'bg-emerald-50 text-emerald-700',
    },

    FAILED: {
        label: 'Failed',
        icon: XCircle,
        style: 'bg-red-50 text-red-700',
    },

    RUNNING: {
        label: 'Running',
        icon: LoaderCircle,
        style: 'bg-blue-50 text-blue-700',
    },
}

export default function AnalysisStatus({
                                           status,
                                       }: AnalysisStatusProps) {

    const config = configuration[status]

    const Icon = config.icon

    return (

        <span className={`inline-flex items-center gap-2 rounded-full px-3 py-1.5 text-xs font-medium ${config.style}`}>

      <Icon className={
          status === 'RUNNING'
              ? 'h-4 w-4 animate-spin'
              : 'h-4 w-4'
      } />

            {config.label}

    </span>
    )
}