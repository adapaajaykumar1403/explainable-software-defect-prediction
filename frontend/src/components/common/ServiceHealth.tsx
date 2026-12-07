import {
    Activity,
    CheckCircle,
    XCircle,
    LoaderCircle,
} from 'lucide-react'

import {
    useBackendHealth,
    useMlHealth,
} from '../../hooks/useHealth'

interface StatusItemProps {
    label: string
    loading: boolean
    online: boolean
}

function StatusItem({
                        label,
                        loading,
                        online,
                    }: StatusItemProps) {

    return (
        <div className="flex items-center justify-between border-b border-slate-100 py-4 last:border-b-0">

      <span className="font-medium text-slate-700">
        {label}
      </span>

            {loading ? (

                <span className="flex items-center gap-2 text-slate-500">

          <LoaderCircle className="h-4 w-4 animate-spin" />

          Checking

        </span>

            ) : online ? (

                <span className="flex items-center gap-2 text-emerald-600">

          <CheckCircle className="h-4 w-4" />

          Operational

        </span>

            ) : (

                <span className="flex items-center gap-2 text-red-600">

          <XCircle className="h-4 w-4" />

          Unavailable

        </span>

            )}

        </div>
    )
}

export default function ServiceHealth() {

    const backend = useBackendHealth()

    const ml = useMlHealth()

    const backendOnline =
        !backend.isError &&
        backend.data?.status === 'UP'

    const mlOnline =
        !ml.isError &&
        ml.data?.status === 'UP'

    return (

        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

            <div className="mb-4 flex items-center gap-3">

                <Activity className="h-6 w-6 text-blue-600" />

                <h2 className="text-xl font-semibold">
                    System Health
                </h2>

            </div>

            <StatusItem
                label="Spring Boot Backend"
                loading={backend.isPending}
                online={backendOnline}
            />

            <StatusItem
                label="FastAPI ML Service"
                loading={ml.isPending}
                online={mlOnline}
            />

            <StatusItem
                label="Random Forest Model"
                loading={ml.isPending}
                online={
                    mlOnline &&
                    ml.data?.model_loaded === true
                }
            />

            <StatusItem
                label="SHAP Explainer"
                loading={ml.isPending}
                online={
                    mlOnline &&
                    ml.data?.explainer_loaded === true
                }
            />

            <p className="mt-4 text-xs text-slate-400">
                Service status refreshes every 15 seconds.
            </p>

        </section>
    )
}