export const METRIC_FEATURES = [
    'wmc',
    'dit',
    'noc',
    'cbo',
    'rfc',
    'lcom',
    'ca',
    'ce',
    'npm',
    'lcom3',
    'loc',
    'dam',
    'moa',
    'mfa',
    'cam',
    'ic',
    'cbm',
    'amc',
    'max_cc',
    'avg_cc',
] as const

export type MetricFeature =
    (typeof METRIC_FEATURES)[number]

export type SoftwareMetrics =
    Record<MetricFeature, number>

export interface ComponentInput {
    component: string
    metrics: SoftwareMetrics
}

export const METRIC_SCHEMA_VERSION = 'promise-20-v1'