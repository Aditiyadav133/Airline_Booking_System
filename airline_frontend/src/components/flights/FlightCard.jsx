import { durationBetween, formatCurrency, formatDateTime, formatTime } from '../../utils/format'
import Button from '../common/Button'
import StatusBadge from '../common/StatusBadge'

export default function FlightCard({ flight, onSelect }) {
  return (
    <article className="surface overflow-hidden">
      <div className="grid gap-5 p-5 md:grid-cols-[1.1fr_1.5fr_auto] md:items-center">
        <div>
          <div className="flex flex-wrap items-center gap-2">
            <p className="font-semibold text-ink">{flight.airlineName}</p>
            <StatusBadge value={flight.status} />
          </div>
          <p className="mt-1 text-sm text-slate-500">Flight {flight.flightNumber}</p>
          <p className="mt-3 text-xs text-slate-500">{formatDateTime(flight.departureTime)}</p>
        </div>

        <div className="grid grid-cols-[1fr_auto_1fr] items-center gap-3">
          <div>
            <p className="text-2xl font-bold tracking-tight text-ink">{formatTime(flight.departureTime)}</p>
            <p className="text-sm font-semibold text-slate-700">{flight.sourceIataCode}</p>
            <p className="mt-1 text-xs text-slate-500">{flight.sourceAirportName}</p>
          </div>
          <div className="min-w-24 text-center">
            <p className="text-xs font-medium text-slate-500">{durationBetween(flight.departureTime, flight.arrivalTime)}</p>
            <div className="my-2 flex items-center">
              <span className="h-2 w-2 rounded-full border-2 border-brand-500 bg-white" />
              <span className="h-px flex-1 bg-slate-300" />
              <span className="h-2 w-2 rounded-full bg-brand-500" />
            </div>
            <p className="text-[11px] uppercase tracking-wide text-slate-400">Travel time</p>
          </div>
          <div className="text-right">
            <p className="text-2xl font-bold tracking-tight text-ink">{formatTime(flight.arrivalTime)}</p>
            <p className="text-sm font-semibold text-slate-700">{flight.destinationIataCode}</p>
            <p className="mt-1 text-xs text-slate-500">{flight.destinationAirportName}</p>
          </div>
        </div>

        <div className="border-t border-slate-100 pt-4 md:border-l md:border-t-0 md:pl-5 md:pt-0">
          <p className="text-xs text-slate-500">Fare per seat</p>
          <p className="mt-1 text-xl font-bold text-ink">{formatCurrency(flight.basePrice)}</p>
          <p className="mt-1 text-xs text-slate-500">{flight.availableSeats} seats available</p>
          <Button className="mt-4 w-full" onClick={() => onSelect(flight)}>Select Flight</Button>
        </div>
      </div>
    </article>
  )
}
