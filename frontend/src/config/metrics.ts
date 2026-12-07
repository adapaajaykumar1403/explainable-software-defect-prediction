import type { MetricFeature } from '../types/metrics'

export interface MetricDefinition {
    name: string
    description: string
}

export const METRIC_DEFINITIONS:
    Record<MetricFeature, MetricDefinition> = {

    wmc: {
        name: 'Weighted Methods per Class',
        description:
            'Combined complexity or weight of methods in a class.',
    },

    dit: {
        name: 'Depth of Inheritance Tree',
        description:
            'Inheritance depth of a class within its hierarchy.',
    },

    noc: {
        name: 'Number of Children',
        description:
            'Number of immediate subclasses derived from a class.',
    },

    cbo: {
        name: 'Coupling Between Object Classes',
        description:
            'Measures coupling between a class and other classes.',
    },

    rfc: {
        name: 'Response for a Class',
        description:
            'Measures methods that may execute in response to a message.',
    },

    lcom: {
        name: 'Lack of Cohesion in Methods',
        description:
            'Measures the lack of relatedness among class methods.',
    },

    ca: {
        name: 'Afferent Coupling',
        description:
            'Measures incoming dependencies from other classes.',
    },

    ce: {
        name: 'Efferent Coupling',
        description:
            'Measures outgoing dependencies on other classes.',
    },

    npm: {
        name: 'Number of Public Methods',
        description:
            'Number of publicly accessible methods in a class.',
    },

    lcom3: {
        name: 'Lack of Cohesion in Methods 3',
        description:
            'An alternative measure of method and attribute cohesion.',
    },

    loc: {
        name: 'Lines of Code',
        description:
            'Measures the size of a software component.',
    },

    dam: {
        name: 'Data Access Metric',
        description:
            'Measures the encapsulation of class attributes.',
    },

    moa: {
        name: 'Measure of Aggregation',
        description:
            'Measures aggregation relationships with other classes.',
    },

    mfa: {
        name: 'Measure of Functional Abstraction',
        description:
            'Measures the extent of inherited functionality.',
    },

    cam: {
        name: 'Cohesion Among Methods of Class',
        description:
            'Measures method cohesion based on parameter types.',
    },

    ic: {
        name: 'Inheritance Coupling',
        description:
            'Measures coupling associated with inheritance.',
    },

    cbm: {
        name: 'Coupling Between Methods',
        description:
            'Measures coupling among methods through inheritance.',
    },

    amc: {
        name: 'Average Method Complexity',
        description:
            'Represents average method size or complexity.',
    },

    max_cc: {
        name: 'Maximum Cyclomatic Complexity',
        description:
            'Maximum cyclomatic complexity among component methods.',
    },

    avg_cc: {
        name: 'Average Cyclomatic Complexity',
        description:
            'Average cyclomatic complexity among component methods.',
    },
}