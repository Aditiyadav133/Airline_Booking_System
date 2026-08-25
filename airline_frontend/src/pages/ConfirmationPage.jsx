import { useCallback, useEffect, useMemo, useState } from 'react'
import { useLocation, useNavigate, useParams } from 'react-router-dom'
import { bookingApi } from '../api/bookingApi'
import { flightApi } from '../api/flightApi'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import LoadingState from '../components/common/LoadingState'
import BookingProgress from '../components/booking/BookingProgress'
import StatusBadge from '../components/common/StatusBadge'
import { getApiErrorMessage } from '../utils/errors'
import { formatCurrency, formatDateTime } from '../utils/format'

export default function ConfirmationPage() {
  const { bookingId } = useParams()
  const location = useLocation()
  const navigate = useNavigate()
  const [booking, setBooking] = useState(null)
  const [flight, setFlight] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const bookingResponse = await bookingApi.getDetails(bookingId)
      setBooking(bookingResponse.data)
      const flightResponse = await flightApi.getById(bookingResponse.data.flightId)
      setFlight(flightResponse.data)
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to load booking confirmation.'))
    } finally {
      setLoading(false)
    }
  }, [bookingId])

  useEffect(() => { load() }, [load])

  const seatsByBookingSeat = useMemo(() => new Map((booking?.seats || []).map((seat) => [seat.bookingSeatId, seat.seatNumber])), [booking])

  if (loading) return <div className="page-wrap py-10"><LoadingState label="Confirming backend booking state…" fullPage /></div>

  const confirmed = booking?.bookingStatus === 'CONFIRMED'
  const paymentLabel = location.state?.paymentVerified ? 'Verified by backend in this session' : 'Not exposed separately by backend'

  return (
    <div className="page-wrap py-8 md:py-10">
      <BookingProgress current="Confirmation" />
      {error ? <Alert type="error">{error}</Alert> : (
        <div className="mx-auto max-w-4xl">
          <div className={`rounded-3xl border p-6 shadow-soft sm:p-8 ${confirmed ? 'border-emerald-200 bg-white' : 'border-amber-200 bg-white'}`}>
            <div className="text-center">
              <div className={`mx-auto grid h-14 w-14 place-items-center rounded-full text-2xl font-bold ${confirmed ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700'}`}>{confirmed ? '✓' : '!'}</div>
              <p className="mt-5 text-xs font-bold uppercase tracking-[0.2em] text-slate-400">Booking status</p>
              <h1 className="mt-2 text-3xl font-bold tracking-tight text-ink">{confirmed ? 'BOOKING CONFIRMED' : `BOOKING ${booking?.bookingStatus || 'UNKNOWN'}`}</h1>
              <p className="mt-2 text-sm text-slate-500">Booking #{booking?.bookingId}</p>
            </div>

            <div className="mt-8 grid gap-4 rounded-2xl bg-slate-50 p-5 sm:grid-cols-2">
              <div>
                <p className="text-xs font-bold uppercase tracking-wider text-slate-400">Flight</p>
                <p className="mt-1 font-semibold text-ink">{flight?.airlineName} · {flight?.flightNumber}</p>
              </div>
              <div className="sm:text-right">
                <p className="text-xs font-bold uppercase tracking-wider text-slate-400">Status</p>
                <div className="mt-1"><StatusBadge value={booking?.bookingStatus} /></div>
              </div>
              <div>
                <p className="text-xs font-bold uppercase tracking-wider text-slate-400">Route</p>
                <p className="mt-1 text-lg font-bold text-ink">{flight?.sourceIataCode} → {flight?.destinationIataCode}</p>
                <p className="text-xs text-slate-500">{flight?.sourceAirportName} → {flight?.destinationAirportName}</p>
              </div>
              <div className="sm:text-right">
                <p className="text-xs font-bold uppercase tracking-wider text-slate-400">Total amount</p>
                <p className="mt-1 text-lg font-bold text-ink">{formatCurrency(booking?.totalAmount)}</p>
              </div>
              <div>
                <p className="text-xs font-bold uppercase tracking-wider text-slate-400">Departure</p>
                <p className="mt-1 font-medium text-slate-700">{formatDateTime(flight?.departureTime)}</p>
              </div>
              <div className="sm:text-right">
                <p className="text-xs font-bold uppercase tracking-wider text-slate-400">Arrival</p>
                <p className="mt-1 font-medium text-slate-700">{formatDateTime(flight?.arrivalTime)}</p>
              </div>
            </div>

            <div className="mt-6">
              <h2 className="text-lg font-semibold text-ink">Passengers & seats</h2>
              <div className="mt-3 divide-y divide-slate-100 rounded-2xl border border-slate-200">
                {(booking?.passengers || []).map((passenger) => (
                  <div key={passenger.passengerId} className="flex items-center justify-between gap-4 px-4 py-3 text-sm">
                    <div><p className="font-semibold text-ink">{passenger.firstName} {passenger.lastName}</p><p className="text-slate-500">Age {passenger.age} · {passenger.gender}</p></div>
                    <span className="rounded-lg bg-brand-50 px-3 py-1.5 font-bold text-brand-700">{seatsByBookingSeat.get(passenger.bookingSeatId) || '—'}</span>
                  </div>
                ))}
              </div>
            </div>

            <div className="mt-6 grid gap-3 sm:grid-cols-2">
              <div className="rounded-xl border border-slate-200 p-4"><p className="text-xs font-bold uppercase tracking-wider text-slate-400">Payment status</p><p className="mt-1 text-sm font-semibold text-ink">{paymentLabel}</p></div>
              <div className="rounded-xl border border-dashed border-slate-300 p-4"><p className="text-xs font-bold uppercase tracking-wider text-slate-400">E-ticket</p><p className="mt-1 text-sm text-slate-500">PDF/email support is reserved for the future backend feature.</p></div>
            </div>

            {!confirmed && <Alert type="warning" className="mt-6">This page does not manufacture a confirmation. The authoritative backend booking status is <strong>{booking?.bookingStatus}</strong>.</Alert>}

            <div className="mt-7 flex flex-wrap justify-center gap-3">
              <Button onClick={() => navigate('/my-bookings')}>My Bookings</Button>
              {/* <Button variant="secondary" disabled title="PDF generation is not implemented by the backend yet">Download Ticket · Later</Button> */}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
