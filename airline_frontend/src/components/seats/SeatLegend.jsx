const items = [
  ['AVAILABLE', 'border-emerald-300 bg-emerald-50'],
  ['SELECTED', 'border-brand-600 bg-brand-600'],
  ['RESERVED', 'border-amber-300 bg-amber-100'],
  ['BOOKED', 'border-slate-400 bg-slate-300'],
  ['CANCELLED', 'border-red-300 bg-red-100'],
]

export default function SeatLegend() {
  return (
    <div className="flex flex-wrap gap-x-4 gap-y-2 text-xs text-slate-600">
      {items.map(([label, style]) => (
        <span key={label} className="inline-flex items-center gap-2">
          <span className={`h-4 w-4 rounded border ${style}`} />
          {label}
        </span>
      ))}
    </div>
  )
}
