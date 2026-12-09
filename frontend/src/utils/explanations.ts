import type {
    AnalysisResponse,
} from '../types/analysis'

import type {
    GlobalImportanceResponse,
    GlobalFeatureImportanceItem,
} from '../types/explanation'

import {
    METRIC_FEATURES,
} from '../types/metrics'

export interface GlobalImportanceSummary {
    topFeature: GlobalFeatureImportanceItem | null
    totalImportance: number
    topThreeImportanceShare: number | null
    topFiveImportanceShare: number | null
}

export function validateGlobalImportance(
    result: GlobalImportanceResponse,
    analysis: AnalysisResponse,
): boolean {

    if (
        !result ||
        analysis.status !== 'COMPLETED' ||

        result.analysis_id !== analysis.id ||
        result.dataset_id !== analysis.dataset_id ||
        result.model_id !== analysis.model_id ||

        result.model_name !== analysis.model_name ||
        result.model_version !== analysis.model_version ||

        result.classification_threshold !==
        analysis.classification_threshold ||

        result.total_components !==
        analysis.total_components ||

        result.number_of_features !==
        METRIC_FEATURES.length ||

        !Array.isArray(result.feature_importance) ||

        result.feature_importance.length !==
        METRIC_FEATURES.length
    ) {
        return false
    }

    const metadata = [
        result.training_dataset,
        result.importance_method,
        result.output_space,
        result.explainer_method,
        result.explainer_version,
        result.explanation_schema_version,
    ]

    if (
        metadata.some(
            (value) =>
                typeof value !== 'string' ||
                value.trim().length === 0,
        )
    ) {
        return false
    }

    const expectedFeatures =
        new Set<string>(METRIC_FEATURES)

    const seenFeatures = new Set<string>()

    const seenIds = new Set<number>()

    let previousImportance = Infinity

    for (
        let index = 0;
        index < result.feature_importance.length;
        index++
    ) {

        const item = result.feature_importance[index]

        if (
            !item ||

            !Number.isSafeInteger(item.importance_id) ||
            item.importance_id <= 0 ||

            seenIds.has(item.importance_id) ||

            !expectedFeatures.has(item.feature) ||
            seenFeatures.has(item.feature) ||

            item.rank !== index + 1 ||

            !Number.isFinite(item.mean_absolute_shap) ||
            item.mean_absolute_shap < 0 ||

            item.mean_absolute_shap >
            previousImportance ||

            typeof item.created_at !== 'string' ||
            Number.isNaN(
                new Date(item.created_at).getTime(),
            )
        ) {
            return false
        }

        seenIds.add(item.importance_id)

        seenFeatures.add(item.feature)

        previousImportance =
            item.mean_absolute_shap
    }

    return seenFeatures.size === expectedFeatures.size
}

export function calculateGlobalImportanceSummary(
    features: GlobalFeatureImportanceItem[],
): GlobalImportanceSummary {

    const totalImportance = features.reduce(

        (sum, item) =>
            sum + item.mean_absolute_shap,

        0,

    )

    const topThreeImportance = features
        .slice(0, 3)
        .reduce(

            (sum, item) =>
                sum + item.mean_absolute_shap,

            0,

        )

    const topFiveImportance = features
        .slice(0, 5)
        .reduce(

            (sum, item) =>
                sum + item.mean_absolute_shap,

            0,

        )

    return {

        topFeature: features[0] ?? null,

        totalImportance,

        topThreeImportanceShare:
            totalImportance > 0
                ? topThreeImportance / totalImportance
                : null,

        topFiveImportanceShare:
            totalImportance > 0
                ? topFiveImportance / totalImportance
                : null,

    }
}

export function calculateImportanceShare(
    importance: number,
    totalImportance: number,
): number | null {

    return totalImportance > 0
        ? importance / totalImportance
        : null
}