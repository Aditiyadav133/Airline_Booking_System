import { formatCurrency, formatDateTime } from '../../utils/format'
import StatusBadge from '../common/StatusBadge'

export default function BookingSummary({ booking, flight }) {
  if (!booking) return null
  const seats = booking.seats || booking.bookingSeats || []

  return (
    <aside className="surface p-5">
      <div className="flex items-start justify-between gap-3">
        <div>
          <p className="text-xs font-bold uppercase tracking-wider text-slate-400">Booking</p>
          <p className="mt-1 text-lg font-semibold text-ink">#{booking.bookingId}</p>
        </div>
        <StatusBadge value={booking.bookingStatus} />
      </div>

      {flight && (
        <div className="mt-5 border-t border-slate-100 pt-4">
          <p className="font-semibold text-ink">{flight.airlineName} · {flight.flightNumber}</p>
          <div className="mt-2 flex items-center justify-between text-sm">
            <span><strong>{flight.sourceIataCode}</strong> → <strong>{flight.destinationIataCode}</strong></span>
          </div>
          <p className="mt-1 text-xs text-slate-500">{formatDateTime(flight.departureTime)}</p>
        </div>
      )}

      <div className="mt-4 border-t border-slate-100 pt-4">
        <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">Seats</p>
        <div className="mt-2 flex flex-wrap gap-2">
          {seats.map((seat) => <span key={seat.bookingSeatId || seat.seatId} className="rounded-lg bg-slate-100 px-2.5 py-1 text-sm font-semibold text-slate-700">{seat.seatNumber}</span>)}
        </div>
      </div>

      <div className="mt-4 flex items-center justify-between border-t border-slate-100 pt-4">
        <span className="text-sm text-slate-500">Total</span>
        <span className="text-lg font-bold text-ink">{formatCurrency(booking.totalAmount)}</span>
      </div>
    </aside>
  )
}
