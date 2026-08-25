import { useCallback, useEffect, useMemo, useState } from 'react'
import { useLocation, useNavigate, useParams } from 'react-router-dom'
import { bookingApi } from '../api/bookingApi'
import { flightApi } from '../api/flightApi'
import { seatApi } from '../api/seatApi'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import LoadingState from '../components/common/LoadingState'
import PageHeader from '../components/common/PageHeader'
import BookingProgress from '../components/booking/BookingProgress'
import SeatMatrix from '../components/seats/SeatMatrix'
import { useAuth } from '../context/AuthContext'
import { clearBookingIntent, getBookingIntent, saveBookingIntent } from '../utils/bookingIntent'
import { getApiErrorMessage, isAuthError } from '../utils/errors'
import { formatCurrency, formatDateTime } from '../utils/format'

export default function SeatSelectionPage() {
  const { flightId } = useParams()
  const navigate = useNavigate()
  const location = useLocation()
  const { isAuthenticated } = useAuth()
  const [flight, setFlight] = useState(location.state?.flight || null)
  const [seats, setSeats] = useState([])
  const [selectedSeatIds, setSelectedSeatIds] = useState([])
  const [loading, setLoading] = useState(true)
  const [creating, setCreating] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  const load = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const [flightResponse, seatResponse] = await Promise.all([
        flightApi.getById(flightId),
        seatApi.getByFlight(flightId),
      ])
      setFlight(flightResponse.data)
      const nextSeats = seatResponse.data || []
      setSeats(nextSeats)

      const intent = getBookingIntent()
      if (intent && String(intent.flightId) === String(flightId)) {
        const availableIds = new Set(nextSeats.filter((seat) => seat.status === 'AVAILABLE').map((seat) => seat.seatId))
        const restored = (intent.selectedSeatIds || []).filter((id) => availableIds.has(id))
        setSelectedSeatIds(restored)
        if (restored.length !== (intent.selectedSeatIds || []).length) {
          setNotice('Some previously selected seats are no longer available and were removed.')
        }
      }
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to load the seat matrix.'))
      if (isAuthError(err)) setNotice('The current backend requires authentication for this request. No fake seat data is shown.')
    } finally {
      setLoading(false)
    }
  }, [flightId])

  useEffect(() => { load() }, [load])

  const selectedSeats = useMemo(() => seats.filter((seat) => selectedSeatIds.includes(seat.seatId)), [seats, selectedSeatIds])
  const total = Number(flight?.basePrice || 0) * selectedSeatIds.length

  const toggle = (seat) => {
    setSelectedSeatIds((current) => current.includes(seat.seatId) ? current.filter((id) => id !== seat.seatId) : [...current, seat.seatId])
    setNotice('')
  }

  const createBooking = async () => {
    if (!selectedSeatIds.length) {
      setError('Select at least one AVAILABLE seat before creating a booking.')
      return
    }

    const intent = {
      flightId: Number(flightId),
      selectedSeatIds,
      returnTo: `/flights/${flightId}/seats`,
    }

    if (!isAuthenticated) {
      saveBookingIntent(intent)
      navigate('/login', { state: { from: intent.returnTo } })
      return
    }

    setCreating(true)
    setError('')
    setNotice('')
    try {
      const response = await bookingApi.create({ flightId: Number(flightId), seatIds: selectedSeatIds })
      clearBookingIntent()
      navigate(`/booking/${response.data.bookingId}/passengers`, { state: { booking: response.data } })
    } catch (err) {
      if (err.response?.status === 409) {
        const seatResponse = await seatApi.getByFlight(flightId).catch(() => null)
        if (seatResponse) {
          const nextSeats = seatResponse.data || []
          const available = new Set(nextSeats.filter((seat) => seat.status === 'AVAILABLE').map((seat) => seat.seatId))
          setSeats(nextSeats)
          setSelectedSeatIds((current) => current.filter((id) => available.has(id)))
        }
        setError('One or more selected seats are no longer available. The seat matrix was refreshed; please review your selection.')
      } else {
        setError(getApiErrorMessage(err, 'Unable to create the booking.'))
      }
    } finally {
      setCreating(false)
    }
  }

  if (loading) return <div className="page-wrap py-10"><LoadingState label="Loading live seat availability…" fullPage /></div>

  return (
    <div className="page-wrap py-8 md:py-10">
      <BookingProgress current="Seats" />
      <PageHeader
        eyebrow="Seat selection"
        title={flight ? `${flight.sourceIataCode} → ${flight.destinationIataCode}` : 'Choose seats'}
        description={flight ? `${flight.airlineName} · ${flight.flightNumber} · ${formatDateTime(flight.departureTime)}` : 'Select seats returned as AVAILABLE by the backend.'}
      />
      {notice && <Alert type="warning" className="mb-5">{notice}</Alert>}
      {error && <Alert type="error" className="mb-5">{error}</Alert>}

      {seats.length ? (
        <div className="grid gap-6 xl:grid-cols-[minmax(0,1fr)_330px]">
          <SeatMatrix seats={seats} selectedSeatIds={selectedSeatIds} onToggle={toggle} />
          <aside className="h-fit space-y-4 xl:sticky xl:top-24">
            <div className="surface p-5">
              <p className="text-xs font-bold uppercase tracking-[0.16em] text-slate-400">Selection summary</p>
              <div className="mt-4 flex flex-wrap gap-2">
                {selectedSeats.length ? selectedSeats.map((seat) => <span key={seat.seatId} className="rounded-lg bg-brand-50 px-3 py-1.5 text-sm font-bold text-brand-700">{seat.seatNumber}</span>) : <span className="text-sm text-slate-500">No seats selected</span>}
              </div>
              <div className="mt-5 space-y-2 border-t border-slate-100 pt-4 text-sm">
                <div className="flex justify-between"><span className="text-slate-500">Seats</span><strong>{selectedSeatIds.length}</strong></div>
                <div className="flex justify-between"><span className="text-slate-500">Fare / seat</span><strong>{formatCurrency(flight?.basePrice)}</strong></div>
                <div className="flex justify-between border-t border-slate-100 pt-3 text-base"><span>Total</span><strong>{formatCurrency(total)}</strong></div>
              </div>
              <Button className="mt-5 w-full" size="lg" disabled={!selectedSeatIds.length || creating} onClick={createBooking}>{creating ? 'Creating booking…' : 'Create Booking'}</Button>
              <p className="mt-3 text-xs leading-5 text-slate-500">Your UI selection does not hold a seat. The backend holds seats only when Create Booking succeeds.</p>
            </div>
          </aside>
        </div>
      ) : !error ? <Alert type="warning">No seats were returned for this flight.</Alert> : null}
    </div>
  )
}
