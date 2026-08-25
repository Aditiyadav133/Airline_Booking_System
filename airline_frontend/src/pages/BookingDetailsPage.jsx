import { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { bookingApi } from '../api/bookingApi'
import { adminApi } from '../api/adminApi'
import { flightApi } from '../api/flightApi'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import ConfirmDialog from '../components/common/ConfirmDialog'
import LoadingState from '../components/common/LoadingState'
import PageHeader from '../components/common/PageHeader'
import StatusBadge from '../components/common/StatusBadge'
import { getApiErrorMessage } from '../utils/errors'
import { formatCurrency, formatDate, formatDateTime } from '../utils/format'

export default function BookingDetailsPage({ adminMode = false }) {
  const { bookingId } = useParams()
  const navigate = useNavigate()
  const [booking, setBooking] = useState(null)
  const [flight, setFlight] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [confirmOpen, setConfirmOpen] = useState(false)
  const [cancelling, setCancelling] = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const bookingResponse = await bookingApi.getDetails(bookingId)
      setBooking(bookingResponse.data)
      const flightResponse = await flightApi.getById(bookingResponse.data.flightId)
      setFlight(flightResponse.data)
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to load booking.'))
    } finally {
      setLoading(false)
    }
  }, [bookingId])

  useEffect(() => { load() }, [load])

  const seatMap = useMemo(() => new Map((booking?.seats || []).map((seat) => [seat.bookingSeatId, seat.seatNumber])), [booking])

  const cancel = async () => {
    setCancelling(true)
    try {
      if (adminMode) await adminApi.bookings.cancelPending(bookingId)
      else await bookingApi.cancelMine(bookingId)
      setConfirmOpen(false)
      await load()
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to cancel booking.'))
      setConfirmOpen(false)
    } finally {
      setCancelling(false)
    }
  }

  if (loading) return <div className="page-wrap py-10"><LoadingState label="Loading booking…" fullPage /></div>

  return (
    <div className="page-wrap py-8 md:py-10">
      <PageHeader
        eyebrow="Booking details"
        title={`Booking #${bookingId}`}
        description="Detailed booking, flight, passenger and seat information from backend APIs."
        actions={<Button variant="secondary" onClick={() => navigate(adminMode ? '/admin/bookings' : '/my-bookings')}>Back</Button>}
      />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}
      {booking && (
        <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_320px]">
          <section className="space-y-5">
            <div className="surface p-6">
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div><p className="text-sm text-slate-500">{flight?.airlineName}</p><h2 className="mt-1 text-2xl font-bold text-ink">{flight?.flightNumber} · {flight?.sourceIataCode} → {flight?.destinationIataCode}</h2></div>
                <StatusBadge value={booking.bookingStatus} />
              </div>
              <div className="mt-6 grid gap-4 border-t border-slate-100 pt-5 sm:grid-cols-2">
                <div><p className="text-xs font-bold uppercase tracking-wider text-slate-400">Departure</p><p className="mt-1 font-medium">{formatDateTime(flight?.departureTime)}</p></div>
                <div><p className="text-xs font-bold uppercase tracking-wider text-slate-400">Arrival</p><p className="mt-1 font-medium">{formatDateTime(flight?.arrivalTime)}</p></div>
              </div>
            </div>
            <div className="surface p-6">
              <h2 className="text-lg font-semibold text-ink">Passengers</h2>
              <div className="mt-3 divide-y divide-slate-100">
                {(booking.passengers || []).length ? booking.passengers.map((passenger) => (
                  <div key={passenger.passengerId} className="flex items-center justify-between gap-4 py-3 text-sm">
                    <div><p className="font-semibold text-ink">{passenger.firstName} {passenger.lastName}</p><p className="text-slate-500">Age {passenger.age} · {passenger.gender}</p></div>
                    <span className="rounded-lg bg-brand-50 px-3 py-1.5 font-bold text-brand-700">{seatMap.get(passenger.bookingSeatId) || '—'}</span>
                  </div>
                )) : <p className="py-5 text-sm text-slate-500">Passenger details have not been submitted.</p>}
              </div>
            </div>
          </section>
          <aside className="surface h-fit p-5 lg:sticky lg:top-24">
            <div className="space-y-3 text-sm">
              <div className="flex justify-between"><span className="text-slate-500">Booking date</span><strong>{formatDate(booking.bookingDate)}</strong></div>
              <div className="flex justify-between"><span className="text-slate-500">Seats</span><strong>{(booking.seats || []).map((seat) => seat.seatNumber).join(', ') || '—'}</strong></div>
              <div className="flex justify-between border-t border-slate-100 pt-3"><span className="text-slate-500">Total</span><strong className="text-lg">{formatCurrency(booking.totalAmount)}</strong></div>
              <div className="border-t border-slate-100 pt-3"><p className="text-xs text-slate-500"></p></div>
            </div>
            {(adminMode ? booking.bookingStatus === 'PENDING' : ['PENDING', 'CONFIRMED'].includes(booking.bookingStatus)) && <Button className="mt-5 w-full" variant="danger" onClick={() => setConfirmOpen(true)}>{adminMode ? 'Admin Cancel Pending' : 'Cancel Booking'}</Button>}
          </aside>
        </div>
      )}
      <ConfirmDialog open={confirmOpen} onClose={() => setConfirmOpen(false)} onConfirm={cancel} title="Cancel this booking?" message={adminMode ? "The admin endpoint only cancels PENDING bookings." : "This changes booking/seat state through the backend. The current backend does not implement Razorpay refunds."} confirmLabel="Cancel booking" danger loading={cancelling} />
    </div>
  )
}
