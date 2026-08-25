import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { adminApi } from '../../api/adminApi'
import AdminTable from '../../components/admin/AdminTable'
import Alert from '../../components/common/Alert'
import Button from '../../components/common/Button'
import ConfirmDialog from '../../components/common/ConfirmDialog'
import LoadingState from '../../components/common/LoadingState'
import PageHeader from '../../components/common/PageHeader'
import Pagination from '../../components/common/Pagination'
import StatusBadge from '../../components/common/StatusBadge'
import { BOOKING_STATUSES } from '../../utils/constants'
import { getApiErrorMessage } from '../../utils/errors'
import { formatCurrency, formatDate } from '../../utils/format'

export default function AdminBookingsPage() {
  const [filters, setFilters] = useState({ status: '', flightId: '', userId: '' })
  const [page, setPage] = useState(0)
  const [direction, setDirection] = useState('desc')
  const [data, setData] = useState({ content: [], totalPages: 0, number: 0, totalElements: 0 })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [cancelTarget, setCancelTarget] = useState(null)
  const [cancelling, setCancelling] = useState(false)

  const load = useCallback(async () => {
    setLoading(true); setError('')
    try {
      const params = { page, size: 10, sortBy: 'bookingDate', direction }
      if (filters.status) params.status = filters.status
      if (filters.flightId) params.flightId = filters.flightId
      if (filters.userId) params.userId = filters.userId
      const response = await adminApi.bookings.list(params)
      const payload = response.data || {}
      setData({ content: payload.content || [], totalPages: payload.totalPages ?? 0, number: payload.number ?? page, totalElements: payload.totalElements ?? 0 })
    } catch (err) { setError(getApiErrorMessage(err, 'Unable to load admin bookings.')) }
    finally { setLoading(false) }
  }, [filters, page, direction])
  useEffect(() => { load() }, [load])

  const cancel = async () => {
    setCancelling(true)
    try { await adminApi.bookings.cancelPending(cancelTarget.bookingId); setCancelTarget(null); await load() }
    catch (err) { setError(getApiErrorMessage(err, 'Unable to cancel pending booking.')); setCancelTarget(null) }
    finally { setCancelling(false) }
  }

  const columns = [
    { key: 'bookingId', label: 'Booking', render: (row) => <div><p className="font-semibold text-ink">#{row.bookingId}</p><p className="text-xs text-slate-500">{formatDate(row.bookingDate)}</p></div> },
    { key: 'userId', label: 'User ID' },
    { key: 'flightId', label: 'Flight ID' },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge value={row.bookingStatus} /> },
    { key: 'amount', label: 'Amount', render: (row) => <span className="font-semibold">{formatCurrency(row.totalAmount)}</span> },
    { key: 'actions', label: 'Actions', render: (row) => <div className="flex gap-2"><Link to={`/admin/bookings/${row.bookingId}`}><Button size="sm" variant="secondary">View</Button></Link>{row.bookingStatus === 'PENDING' && <Button size="sm" variant="ghost" onClick={() => setCancelTarget(row)}>Cancel</Button>}</div> },
  ]

  return (
    <div>
      <PageHeader eyebrow="Admin" title="Bookings" description="Filter by actual backend-supported status, flightId and userId parameters." />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}
      <div className="surface mb-5 grid gap-3 p-4 sm:grid-cols-2 xl:grid-cols-5">
        <select className="field" value={filters.status} onChange={(e) => { setFilters({ ...filters, status: e.target.value }); setPage(0) }}><option value="">All statuses</option>{BOOKING_STATUSES.map((status) => <option key={status}>{status}</option>)}</select>
        <input className="field" type="number" min="1" placeholder="Flight ID" value={filters.flightId} onChange={(e) => { setFilters({ ...filters, flightId: e.target.value }); setPage(0) }} />
        <input className="field" type="number" min="1" placeholder="User ID" value={filters.userId} onChange={(e) => { setFilters({ ...filters, userId: e.target.value }); setPage(0) }} />
        <select className="field" value={direction} onChange={(e) => { setDirection(e.target.value); setPage(0) }}><option value="desc">Newest first</option><option value="asc">Oldest first</option></select>
        <Button variant="secondary" onClick={() => { setFilters({ status: '', flightId: '', userId: '' }); setDirection('desc'); setPage(0) }}>Clear filters</Button>
      </div>
      <p className="mb-3 text-sm text-slate-500">{data.totalElements} booking{data.totalElements === 1 ? '' : 's'}</p>
      {loading ? <LoadingState label="Loading bookings…" /> : <><AdminTable columns={columns} rows={data.content} getKey={(row) => row.bookingId} /><Pagination page={data.number} totalPages={data.totalPages} onPageChange={setPage} /></>}
      <ConfirmDialog open={Boolean(cancelTarget)} onClose={() => setCancelTarget(null)} onConfirm={cancel} title="Cancel pending booking?" message="This uses the admin DELETE endpoint, which only supports PENDING bookings." confirmLabel="Cancel booking" danger loading={cancelling} />
    </div>
  )
}
