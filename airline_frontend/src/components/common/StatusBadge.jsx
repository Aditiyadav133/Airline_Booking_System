export default function StatusBadge({ value }) {
  const normalized = String(value || 'UNKNOWN').toUpperCase()
  const styles = {
    AVAILABLE: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    SELECTED: 'bg-brand-50 text-brand-700 ring-brand-200',
    RESERVED: 'bg-amber-50 text-amber-700 ring-amber-200',
    BOOKED: 'bg-slate-100 text-slate-700 ring-slate-200',
    PENDING: 'bg-amber-50 text-amber-700 ring-amber-200',
    CONFIRMED: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    CANCELLED: 'bg-red-50 text-red-700 ring-red-200',
    REFUNDED: 'bg-purple-50 text-purple-700 ring-purple-200',
    SCHEDULED: 'bg-brand-50 text-brand-700 ring-brand-200',
    DELAYED: 'bg-amber-50 text-amber-700 ring-amber-200',
    BOARDING: 'bg-cyan-50 text-cyan-700 ring-cyan-200',
    DEPARTED: 'bg-slate-100 text-slate-700 ring-slate-200',
    ARRIVED: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    ACTIVE: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    MAINTENANCE: 'bg-amber-50 text-amber-700 ring-amber-200',
    RETIRED: 'bg-slate-100 text-slate-700 ring-slate-200',
  }

  return (
    <span className={`inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ring-1 ring-inset ${styles[normalized] || 'bg-slate-100 text-slate-700 ring-slate-200'}`}>
      {normalized.replaceAll('_', ' ')}
    </span>
  )
}
