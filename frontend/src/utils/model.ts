import type {
    ModelMetadata,
    ModelResponse,
} from '../types/model'

import type {
    DatasetResponse,
} from '../types/dataset'

import {
    METRIC_FEATURES,
    METRIC_SCHEMA_VERSION,
} from '../types/metrics'

export function sameModelIdentity(
    registered: ModelMetadata,
    live: ModelMetadata,
): boolean {

    return (
        registered.model_key === live.model_key &&
        registered.model_version === live.model_version &&
        registered.artifact_sha256 === live.artifact_sha256 &&
        registered.config_sha256 === live.config_sha256
    )
}

export function isModelCompatible(
    model: ModelResponse,
    dataset: DatasetResponse,
): boolean {

    return (
        model.is_active &&
        model.metric_schema_version ===
        dataset.metric_schema_version &&
        model.metric_schema_version ===
        METRIC_SCHEMA_VERSION &&
        model.number_of_features ===
        METRIC_FEATURES.length
    )
}

export function formatAlgorithm(
    algorithm: string,
): string {

    return algorithm
        .toLowerCase()
        .split('_')
        .map((word) =>
            word.charAt(0).toUpperCase() + word.slice(1),
        )
        .join(' ')
}