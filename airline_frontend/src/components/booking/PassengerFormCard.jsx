import FormField from '../common/FormField'

export default function PassengerFormCard({ index, seat, value, onChange, errors = {} }) {
  const update = (key, nextValue) => onChange(index, { ...value, [key]: nextValue })

  return (
    <div className="surface p-5">
      <div className="mb-5 flex items-center justify-between gap-3 border-b border-slate-100 pb-4">
        <div>
          <p className="font-semibold text-ink">Passenger {index + 1}</p>
          <p className="text-sm text-slate-500">Assigned seat {seat.seatNumber}</p>
        </div>
        <span className="rounded-lg bg-brand-50 px-3 py-1.5 text-sm font-bold text-brand-700">{seat.seatNumber}</span>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <FormField label="First name" error={errors.firstName}>
          <input className="field" value={value.firstName} onChange={(e) => update('firstName', e.target.value)} maxLength={80} />
        </FormField>
        <FormField label="Last name" error={errors.lastName}>
          <input className="field" value={value.lastName} onChange={(e) => update('lastName', e.target.value)} maxLength={80} />
        </FormField>
        <FormField label="Age" error={errors.age}>
          <input className="field" type="number" min="1" value={value.age} onChange={(e) => update('age', e.target.value)} />
        </FormField>
        <FormField label="Gender" error={errors.gender} hint="Backend accepts a non-empty text value.">
          <input className="field" value={value.gender} onChange={(e) => update('gender', e.target.value)} placeholder="e.g. Male, Female" />
        </FormField>
      </div>
    </div>
  )
}
