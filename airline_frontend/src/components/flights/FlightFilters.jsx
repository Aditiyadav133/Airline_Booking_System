import Button from '../common/Button'

export default function FlightFilters({ airlines, values, onChange, onClear, resultCount }) {
  return (
    <div className="surface p-4">
      <div className="mb-4 flex items-center justify-between gap-3">
        <div>
          <p className="font-semibold text-ink">Refine results</p>
          <p className="text-xs text-slate-500">{resultCount} matching flight{resultCount === 1 ? '' : 's'}</p>
        </div>
        <Button size="sm" variant="ghost" onClick={onClear}>Clear</Button>
      </div>

      <div className="space-y-4">
        <label className="block">
          <span className="field-label">Airline</span>
          <select className="field" value={values.airline} onChange={(e) => onChange({ ...values, airline: e.target.value })}>
            <option value="">All airlines</option>
            {airlines.map((airline) => <option key={airline} value={airline}>{airline}</option>)}
          </select>
        </label>

        <div>
          <span className="field-label">Price range</span>
          <div className="grid grid-cols-2 gap-2">
            <input className="field" type="number" min="0" step="100" placeholder="Min" value={values.minPrice} onChange={(e) => onChange({ ...values, minPrice: e.target.value })} />
            <input className="field" type="number" min="0" step="100" placeholder="Max" value={values.maxPrice} onChange={(e) => onChange({ ...values, maxPrice: e.target.value })} />
          </div>
        </div>

        <label className="block">
          <span className="field-label">Departure time</span>
          <select className="field" value={values.departureBand} onChange={(e) => onChange({ ...values, departureBand: e.target.value })}>
            <option value="">Any time</option>
            <option value="morning">Morning · before 12:00</option>
            <option value="afternoon">Afternoon · 12:00–17:59</option>
            <option value="evening">Evening · 18:00 onward</option>
          </select>
        </label>
      </div>
    </div>
  )
}
