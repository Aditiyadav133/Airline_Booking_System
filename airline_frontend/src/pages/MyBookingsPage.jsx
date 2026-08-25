

import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { bookingApi } from '../api/bookingApi'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import ConfirmDialog from '../components/common/ConfirmDialog'
import EmptyState from '../components/common/EmptyState'
import LoadingState from '../components/common/LoadingState'
import PageHeader from '../components/common/PageHeader'
import Pagination from '../components/common/Pagination'
import StatusBadge from '../components/common/StatusBadge'
import { getApiErrorMessage } from '../utils/errors'
import { formatCurrency, formatDate, formatDateTime } from '../utils/format'

export default function MyBookingsPage() {
  const [page, setPage] = useState(0)
  const [direction, setDirection] = useState('desc')
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0, number: 0 })
  const [details, setDetails] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [cancelId, setCancelId] = useState(null)
  const [cancelling, setCancelling] = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const response = await bookingApi.getMine({ page, size: 10, sortBy: 'bookingDate', direction })
      const payload = response.data || {}
      const content = payload.content || []
      setData({
        content,
        totalPages: payload.totalPages ?? 0,
        totalElements: payload.totalElements ?? content.length,
        number: payload.number ?? page,
      })
      const detailPairs = await Promise.all(content.map(async (booking) => {
        try {
          const detail = await bookingApi.getDetails(booking.bookingId)
          return [booking.bookingId, detail.data]
        } catch {
          return [booking.bookingId, null]
        }
      }))
      setDetails(Object.fromEntries(detailPairs))
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to load your bookings.'))
    } finally {
      setLoading(false)
    }
  }, [page, direction])

  useEffect(() => { load() }, [load])

  const cancel = async () => {
    setCancelling(true)
    try {
      await bookingApi.cancelMine(cancelId)
      setCancelId(null)
      await load()
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to cancel this booking.'))
      setCancelId(null)
    } finally {
      setCancelling(false)
    }
  }

  return (
    <div className="page-wrap py-8 md:py-10">
      <PageHeader
        eyebrow="Account"
        title="My bookings"
        description="View and manage all your bookings in one place.Check your trip details and payment details."
        actions={
          <select className="field max-w-48" value={direction} onChange={(e) => { setDirection(e.target.value); setPage(0) }}>
            <option value="desc">Newest first</option><option value="asc">Oldest first</option>
          </select>
        }
      />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}
      {loading ? <LoadingState label="Loading your bookings…" /> : data.content.length ? (
        <>
          <div className="space-y-4">
            {data.content.map((booking) => {
              const seatData = details[booking.bookingId]?.seats || []
              const cancellable = ['PENDING', 'CONFIRMED'].includes(booking.bookingStatus)
              return (
                <article key={booking.bookingId} className="surface p-5">
                  <div className="grid gap-5 lg:grid-cols-[1fr_1.3fr_auto] lg:items-center">
                    <div>
                      <div className="flex flex-wrap items-center gap-2"><p className="font-semibold text-ink">Booking #{booking.bookingId}</p><StatusBadge value={booking.bookingStatus} /></div>
                      <p className="mt-2 text-sm text-slate-500">Booked {formatDate(booking.bookingDate)}</p>
                      <p className="mt-1 text-sm font-semibold text-slate-700">{booking.airlineName} · {booking.flightNumber}</p>
                    </div>
                    <div>
                      <p className="text-lg font-bold text-ink">{booking.sourceIataCode} → {booking.destinationIataCode}</p>
                      <p className="text-sm text-slate-500">{booking.sourceAirportName} → {booking.destinationAirportName}</p>
                      <p className="mt-2 text-xs text-slate-500">{formatDateTime(booking.departureTime)}</p>
                      <div className="mt-2 flex flex-wrap gap-1.5">
                        {seatData.length ? seatData.map((seat) => <span key={seat.bookingSeatId} className="rounded-md bg-slate-100 px-2 py-1 text-xs font-semibold text-slate-600">{seat.seatNumber}</span>) : <span className="text-xs text-slate-400">Seat details unavailable</span>}
                      </div>
                    </div>
                    <div className="flex flex-col gap-2 lg:items-end">
                      <p className="text-lg font-bold text-ink">{formatCurrency(booking.totalAmount)}</p>
                      <div className="flex flex-wrap gap-2">
                        <Link to={`/my-bookings/${booking.bookingId}`}><Button size="sm" variant="secondary">Details</Button></Link>
                        {cancellable && <Button size="sm" variant="ghost" onClick={() => setCancelId(booking.bookingId)}>Cancel</Button>}
                      </div>
                    </div>
                  </div>
                </article>
              )
            })}
          </div>
          <Pagination page={data.number} totalPages={data.totalPages} onPageChange={setPage} />
        </>
      ) : <EmptyState title="No bookings yet" description="Your backend booking history is empty." action={<Link to="/flights"><Button>Search flights</Button></Link>} />}

      <ConfirmDialog
        open={Boolean(cancelId)}
        onClose={() => setCancelId(null)}
        onConfirm={cancel}
        title="Cancel booking?"
        message="The backend supports cancellation, but it does not implement a Razorpay refund flow. Cancellation must not be interpreted as a refund."
        confirmLabel="Cancel booking"
        danger
        loading={cancelling}
      />
    </div>
  )
}
