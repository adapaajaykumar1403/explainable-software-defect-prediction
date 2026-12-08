import {
    Brain,
    ArrowRight,
    PlayCircle,
} from 'lucide-react'

import { Link } from 'react-router'

import type {
    ModelResponse,
    LiveModelInfoResponse,
} from '../../types/model'

import { sameModelIdentity } from '../../utils/model'

interface ModelCardProps {
    model: ModelResponse
    liveModel?: LiveModelInfoResponse
}

export default function ModelCard({
                                      model,
                                      liveModel,
                                  }: ModelCardProps) {

    const identityMatches =
        liveModel !== undefined &&
        sameModelIdentity(model, liveModel)

    const metadata = [
        {
            label: 'Training Dataset',
            value: model.training_dataset,
        },
        {
            label: 'Software Metrics',
            value: model.number_of_features,
        },
        {
            label: 'Threshold',
            value: model.classification_threshold.toFixed(2),
        },
        {
            label: 'Metric Schema',
            value: model.metric_schema_version,
        },
    ]

    return (

        <article className="flex flex-col rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

            <div className="flex items-start gap-4">

                <div className="shrink-0 rounded-xl bg-blue-50 p-3">

                    <Brain className="h-8 w-8 text-blue-600" />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="break-words text-xl font-bold text-slate-900">
                        {model.model_name}
                    </h2>

                    <p className="mt-1 text-sm text-slate-500">
                        Version {model.model_version}
                    </p>

                </div>

                <span className={
                    model.is_active
                        ? 'rounded-full bg-emerald-50 px-3 py-1 text-xs font-medium text-emerald-700'
                        : 'rounded-full bg-slate-100 px-3 py-1 text-xs font-medium text-slate-500'
                }>
          {model.is_active ? 'Active' : 'Inactive'}
        </span>

            </div>

            <dl className="mt-6 grid grid-cols-2 gap-5 rounded-lg bg-slate-50 p-4">

                {metadata.map((item) => (

                    <div key={item.label}>

                        <dt className="text-xs text-slate-500">
                            {item.label}
                        </dt>

                        <dd className="mt-1 break-all text-sm font-semibold text-slate-800">
                            {item.value}
                        </dd>

                    </div>

                ))}

            </dl>

            <div className="mt-5">

        <span className={
            identityMatches
                ? 'text-sm font-medium text-emerald-600'
                : 'text-sm font-medium text-amber-600'
        }>

          {liveModel === undefined

              ? 'Live model identity not verified'

              : identityMatches

                  ? 'Matches currently loaded model'

                  : 'Does not match currently loaded model'}

        </span>

            </div>

            <div className="mt-auto pt-5">

                <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-5">

                    <Link
                        to={`/models/${model.id}`}
                        className="inline-flex items-center gap-2 text-sm font-semibold text-blue-600 hover:text-blue-800"
                    >

                        View Details

                        <ArrowRight className="h-4 w-4" />

                    </Link>

                    {model.is_active && (

                        <Link
                            to={`/analyses/new?modelId=${model.id}`}
                            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                        >

                            <PlayCircle className="h-4 w-4" />

                            Use Model

                        </Link>

                    )}

                </div>

            </div>

        </article>
    )
}