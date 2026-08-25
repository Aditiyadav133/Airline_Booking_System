import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { adminApi } from '../../api/adminApi'
import Alert from '../../components/common/Alert'
import Button from '../../components/common/Button'
import LoadingState from '../../components/common/LoadingState'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import { getApiErrorMessage } from '../../utils/errors'
import { formatCurrency, formatDate } from '../../utils/format'

export default function AdminDashboardPage() {
  const [state, setState] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([
      adminApi.airlines.list(),
      adminApi.airports.list(),
      adminApi.aircraft.list(),
      adminApi.flights.list(),
      adminApi.bookings.list({ page: 0, size: 5, sortBy: 'bookingDate', direction: 'desc' }),
    ])
      .then(([airlines, airports, aircraft, flights, bookings]) => setState({
        airlines: airlines.data || [],
        airports: airports.data || [],
        aircraft: aircraft.data || [],
        flights: flights.data || [],
        bookings: bookings.data || {},
      }))
      .catch((err) => setError(getApiErrorMessage(err, 'Unable to load admin overview.')))
  }, [])

  return (
    <div>
      <PageHeader eyebrow="Admin" title="Operations overview" description="Monitor and manage your airline operations from one central dashboard." />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}
      {!state && !error ? <LoadingState label="Loading admin overview…" /> : state && (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            {[
              ['Airlines', state.airlines.length, '/admin/airlines', 'bg-brand-50 text-brand-700'],
              ['Airports', state.airports.length, '/admin/airports', 'bg-cyan-50 text-cyan-700'],
              ['Aircraft', state.aircraft.length, '/admin/aircraft', 'bg-violet-50 text-violet-700'],
              ['Bookings', state.bookings.totalElements ?? (state.bookings.content || []).length, '/admin/bookings', 'bg-orange-50 text-orange-700'],
            ].map(([label, value, to, color]) => (
              <Link key={label} to={to} className="surface p-5 transition hover:-translate-y-0.5 hover:border-brand-200">
                <span className={`inline-flex rounded-lg px-2.5 py-1 text-xs font-bold ${color}`}>{label}</span>
                <p className="mt-5 text-3xl font-bold tracking-tight text-ink">{value}</p>
                <p className="mt-1 text-xs text-slate-500">Manage {label.toLowerCase()}</p>
              </Link>
            ))}
          </div>

          <div className="mt-6 grid gap-6 xl:grid-cols-[1.3fr_.7fr]">
            <section className="surface p-5">
              <div className="flex items-center justify-between gap-3"><div><h2 className="font-semibold text-ink">Recent bookings</h2><p className="text-xs text-slate-500">Stay up to date with the latest bookings and their current status.</p></div><Link to="/admin/bookings"><Button size="sm" variant="secondary">View all</Button></Link></div>
              <div className="mt-4 divide-y divide-slate-100">
                {(state.bookings.content || []).length ? state.bookings.content.map((booking) => (
                  <div key={booking.bookingId} className="flex flex-wrap items-center justify-between gap-3 py-3 text-sm">
                    <div><p className="font-semibold text-ink">#{booking.bookingId} · Flight {booking.flightId}</p><p className="text-xs text-slate-500">User {booking.userId} · {formatDate(booking.bookingDate)}</p></div>
                    <div className="text-right"><StatusBadge value={booking.bookingStatus} /><p className="mt-1 font-semibold">{formatCurrency(booking.totalAmount)}</p></div>
                  </div>
                )) : <p className="py-8 text-center text-sm text-slate-500">No bookings returned.</p>}
              </div>
            </section>

            <section className="surface p-5">
              <h2 className="font-semibold text-ink">Flight state</h2>
              <p className="mt-1 text-xs text-slate-500">Get a quick overview of your flights based on their current operational status.</p>
              <div className="mt-5 space-y-3">
                {['SCHEDULED', 'BOARDING', 'DELAYED', 'DEPARTED', 'ARRIVED', 'CANCELLED'].map((status) => (
                  <div key={status} className="flex items-center justify-between text-sm"><StatusBadge value={status} /><strong>{state.flights.filter((flight) => flight.status === status).length}</strong></div>
                ))}
              </div>
            </section>
          </div>
        </>
      )}
    </div>
  )
}
