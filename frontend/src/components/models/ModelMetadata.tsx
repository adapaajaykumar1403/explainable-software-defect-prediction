import type { ModelResponse } from '../../types/model'

import {
    formatDate,
    formatPercentage,
} from '../../utils/format'

import { formatAlgorithm } from '../../utils/model'

interface ModelMetadataProps {
    model: ModelResponse
}

export default function ModelMetadata({
                                          model,
                                      }: ModelMetadataProps) {

    const metadata = [
        {
            label: 'Model ID',
            value: model.id,
        },
        {
            label: 'Model Key',
            value: model.model_key,
        },
        {
            label: 'Algorithm',
            value: formatAlgorithm(model.algorithm),
        },
        {
            label: 'Model Version',
            value: model.model_version,
        },
        {
            label: 'Training Dataset',
            value: model.training_dataset,
        },
        {
            label: 'Software Metrics',
            value: model.number_of_features,
        },
        {
            label: 'Classification Threshold',
            value: `${model.classification_threshold.toFixed(2)} (${formatPercentage(model.classification_threshold)})`,
        },
        {
            label: 'Metric Schema',
            value: model.metric_schema_version,
        },
        {
            label: 'Registry Status',
            value: model.is_active ? 'Active' : 'Inactive',
        },
        {
            label: 'Registered At',
            value: formatDate(model.created_at),
        },
    ]

    const fingerprints = [
        {
            label: 'Artifact SHA-256',
            value: model.artifact_sha256,
        },
        {
            label: 'Configuration SHA-256',
            value: model.config_sha256,
        },
    ]

    return (

        <div className="space-y-6">

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <h2 className="mb-5 text-lg font-semibold text-slate-900">
                    Model Configuration
                </h2>

                <dl className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-3">

                    {metadata.map((item) => (

                        <div key={item.label}>

                            <dt className="text-sm text-slate-500">
                                {item.label}
                            </dt>

                            <dd className="mt-1 break-words text-sm font-semibold text-slate-800">
                                {item.value}
                            </dd>

                        </div>

                    ))}

                </dl>

            </section>

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <h2 className="mb-5 text-lg font-semibold text-slate-900">
                    Model Provenance
                </h2>

                <p className="text-sm text-slate-500">
                    Artifact Reference
                </p>

                <p className="mt-2 break-all rounded-lg bg-slate-50 p-3 font-mono text-sm text-slate-700">

                    {model.artifact_reference}

                </p>

                {fingerprints.map((item) => (

                    <div key={item.label} className="mt-5">

                        <p className="text-sm text-slate-500">
                            {item.label}
                        </p>

                        <p className="mt-2 break-all rounded-lg bg-slate-50 p-3 font-mono text-xs text-slate-700">
                            {item.value}
                        </p>

                    </div>

                ))}

                <p className="mt-5 text-xs leading-relaxed text-slate-500">

                    These fingerprints identify the registered
                    model artifact and its configuration, supporting
                    reproducible historical analyses.

                </p>

            </section>

        </div>
    )
}