interface PredictionLabelProps {
    label: 0 | 1 | null
}

export default function PredictionLabel({
                                            label,
                                        }: PredictionLabelProps) {

    const style =
        label === 1
            ? 'bg-red-50 text-red-700'
            : label === 0
                ? 'bg-emerald-50 text-emerald-700'
                : 'bg-slate-100 text-slate-500'

    const text =
        label === 1
            ? 'Defective'
            : label === 0
                ? 'Non-defective'
                : 'Unknown'

    return (
        <span
            className={`inline-flex whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-medium ${style}`}
        >
      {text}
    </span>
    )
}