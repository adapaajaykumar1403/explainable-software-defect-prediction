import { Fingerprint } from 'lucide-react'

import type {
    GlobalImportanceResponse,
} from '../../types/explanation'

import {
    formatDate,
    formatPercentage,
} from '../../utils/format'

interface GlobalImportanceMetadataProps {
    result: GlobalImportanceResponse
}

export default function GlobalImportanceMetadata({
                                                     result,
                                                 }: GlobalImportanceMetadataProps) {

    const metadata = [

        {
            label: 'Analysis ID',
            value: result.analysis_id,
        },

        {
            label: 'Dataset ID',
            value: result.dataset_id,
        },

        {
            label: 'Model ID',
            value: result.model_id,
        },

        {
            label: 'Model Name',
            value: result.model_name,
        },

        {
            label: 'Model Version',
            value: result.model_version,
        },

        {
            label: 'Training Dataset',
            value: result.training_dataset,
        },

        {
            label: 'Classification Threshold',
            value: formatPercentage(
                result.classification_threshold,
            ),
        },

        {
            label: 'Evaluated Components',
            value: result.total_components,
        },

        {
            label: 'Software Metrics',
            value: result.number_of_features,
        },

        {
            label: 'Importance Method',
            value: result.importance_method,
        },

        {
            label: 'Output Space',
            value: result.output_space,
        },

        {
            label: 'Explainer Method',
            value: result.explainer_method,
        },

        {
            label: 'Explainer Version',
            value: result.explainer_version,
        },

        {
            label: 'Explanation Schema',
            value: result.explanation_schema_version,
        },

        {
            label: 'Stored At',
            value: formatDate(
                result.feature_importance[0]?.created_at,
            ),
        },

    ]

    return (

        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

            <div className="mb-5 flex items-center gap-3">

                <Fingerprint className="h-6 w-6 text-blue-600" />

                <h2 className="text-lg font-semibold text-slate-900">

                    Explanation Provenance

                </h2>

            </div>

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

            <div className="mt-6 rounded-lg bg-slate-50 p-4 text-xs leading-relaxed text-slate-600">

                This explanation is associated with a specific
                historical analysis and registered model version.
                The importance values and explanation metadata
                are preserved in the database for traceability.

            </div>

        </section>
    )
}