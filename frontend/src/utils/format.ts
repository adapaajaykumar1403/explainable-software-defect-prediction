export function formatDate(
    value: string | null | undefined,
): string {

    if (!value) {
        return '—'
    }

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) {
        return '—'
    }

    return new Intl.DateTimeFormat('en-IN', {
        dateStyle: 'medium',
        timeStyle: 'short',
    }).format(date)
}

export function formatNumber(
    value: number,
): string {

    return new Intl.NumberFormat('en-IN').format(value)
}

export function formatPercentage(
    value: number,
    digits = 2,
): string {

    return `${(value * 100).toFixed(digits)}%`
}