import { useCallback, useEffect, useMemo, useState } from 'react'
import { adminApi } from '../../api/adminApi'
import AdminTable from '../../components/admin/AdminTable'
import Alert from '../../components/common/Alert'
import Button from '../../components/common/Button'
import ConfirmDialog from '../../components/common/ConfirmDialog'
import FormField from '../../components/common/FormField'
import LoadingState from '../../components/common/LoadingState'
import Modal from '../../components/common/Modal'
import PageHeader from '../../components/common/PageHeader'
import StatusBadge from '../../components/common/StatusBadge'
import { FLIGHT_STATUSES } from '../../utils/constants'
import { getApiErrorMessage } from '../../utils/errors'
import { formatCurrency, formatDateTime, toDateTimeLocal } from '../../utils/format'

const emptyForm = {
  flightNumber: '', airlineId: '', aircraftId: '', sourceAirportId: '', destinationAirportId: '',
  departureTime: '', arrivalTime: '', basePrice: '', status: 'SCHEDULED',
}
const getAirportId = (airport) => airport?.id ?? airport?.airportId ?? null

export default function AdminFlightsPage() {
  const [rows, setRows] = useState([])
  const [airlines, setAirlines] = useState([])
  const [airports, setAirports] = useState([])
  const [aircraft, setAircraft] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const [saving, setSaving] = useState(false)
  const [action, setAction] = useState(null)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const [flightResponse, airlineResponse, airportResponse, aircraftResponse] = await Promise.all([
        adminApi.flights.list(), adminApi.airlines.list(), adminApi.airports.list(), adminApi.aircraft.list(),
      ])
      setRows(flightResponse.data || [])
      setAirlines(airlineResponse.data || [])
      setAirports(airportResponse.data || [])
      setAircraft(aircraftResponse.data || [])
    } catch (err) { setError(getApiErrorMessage(err, 'Unable to load flights.')) }
    finally { setLoading(false) }
  }, [])
  useEffect(() => { load() }, [load])

  const airportsUsable = useMemo(() => airports.length > 0 && airports.every((airport) => getAirportId(airport) != null), [airports])
  const filteredAircraft = useMemo(() => form.airlineId ? aircraft.filter((item) => String(item.airlineId) === String(form.airlineId)) : aircraft, [aircraft, form.airlineId])

  const openCreate = () => {
    setEditing(null)
    setForm({ ...emptyForm, airlineId: airlines[0]?.airlineId || '' })
    setModalOpen(true)
  }
  const openEdit = (row) => {
    setEditing(row)
    setForm({
      flightNumber: row.flightNumber || '', airlineId: row.airlineId || '', aircraftId: row.aircraftId || '',
      sourceAirportId: row.sourceAirportId || '', destinationAirportId: row.destinationAirportId || '',
      departureTime: toDateTimeLocal(row.departureTime), arrivalTime: toDateTimeLocal(row.arrivalTime),
      basePrice: row.basePrice ?? '', status: row.status || 'SCHEDULED',
    })
    setModalOpen(true)
  }

  const save = async (event) => {
    event.preventDefault(); setSaving(true); setError('')
    const base = {
      aircraftId: Number(form.aircraftId), sourceAirportId: Number(form.sourceAirportId), destinationAirportId: Number(form.destinationAirportId),
      departureTime: form.departureTime, arrivalTime: form.arrivalTime, basePrice: Number(form.basePrice),
    }
    try {
      if (editing) await adminApi.flights.update(editing.flightId, { ...base, status: form.status })
      else await adminApi.flights.create({ ...base, flightNumber: form.flightNumber, airlineId: Number(form.airlineId) })
      setModalOpen(false); await load()
    } catch (err) { setError(getApiErrorMessage(err, 'Unable to save flight.')) }
    finally { setSaving(false) }
  }

  const confirmAction = async () => {
    if (!action) return
    setSaving(true)
    try {
      if (action.type === 'cancel') await adminApi.flights.cancel(action.row.flightId)
      else await adminApi.flights.remove(action.row.flightId)
      setAction(null); await load()
    } catch (err) { setError(getApiErrorMessage(err, `Unable to ${action.type} flight.`)); setAction(null) }
    finally { setSaving(false) }
  }

  const columns = [
    { key: 'flightNumber', label: 'Flight', render: (row) => <div><p className="font-semibold text-ink">{row.flightNumber}</p><p className="text-xs text-slate-500">{row.airlineName}</p></div> },
    { key: 'route', label: 'Route', render: (row) => <div><p className="font-semibold">{row.sourceIataCode} → {row.destinationIataCode}</p><p className="text-xs text-slate-500">{row.sourceAirportName} → {row.destinationAirportName}</p></div> },
    { key: 'departure', label: 'Departure', render: (row) => formatDateTime(row.departureTime) },
    { key: 'aircraft', label: 'Aircraft', render: (row) => <div><p>{row.aircraftModel}</p><p className="text-xs text-slate-500">{row.registrationNumber}</p></div> },
    { key: 'price', label: 'Base price', render: (row) => formatCurrency(row.basePrice) },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge value={row.status} /> },
    { key: 'actions', label: 'Actions', render: (row) => <div className="flex flex-wrap gap-2"><Button size="sm" variant="secondary" disabled={!airportsUsable} onClick={() => openEdit(row)}>Edit</Button>{row.status !== 'CANCELLED' && <Button size="sm" variant="ghost" onClick={() => setAction({ type: 'cancel', row })}>Cancel</Button>}<Button size="sm" variant="ghost" onClick={() => setAction({ type: 'delete', row })}>Delete</Button></div> },
  ]

  return (
    <div>
      <PageHeader eyebrow="Admin" title="Flights" description="Create, update, cancel and delete using the exact FlightController contracts." actions={<Button onClick={openCreate} disabled={!airportsUsable}>Add flight</Button>} />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}
      {!airportsUsable && <Alert type="warning" className="mb-5" title="Airport IDs are unavailable">The current AirportResponseDto can return rows without an ID. Flight creation is disabled rather than guessing source/destination IDs.</Alert>}
      {loading ? <LoadingState label="Loading flights…" /> : <AdminTable columns={columns} rows={rows} getKey={(row) => row.flightId} />}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editing ? `Edit ${editing.flightNumber}` : 'Add flight'} maxWidth="max-w-3xl">
        <form onSubmit={save} className="grid gap-4 sm:grid-cols-2">
          {!editing && <FormField label="Flight number"><input className="field" required value={form.flightNumber} onChange={(e) => setForm({ ...form, flightNumber: e.target.value })} /></FormField>}
          {!editing && <FormField label="Airline"><select className="field" required value={form.airlineId} onChange={(e) => setForm({ ...form, airlineId: e.target.value, aircraftId: '' })}><option value="">Select airline</option>{airlines.map((airline) => <option key={airline.airlineId} value={airline.airlineId}>{airline.airlineName}</option>)}</select></FormField>}
          <FormField label="Aircraft"><select className="field" required value={form.aircraftId} onChange={(e) => setForm({ ...form, aircraftId: e.target.value })}><option value="">Select aircraft</option>{filteredAircraft.map((item) => <option key={item.aircraftId} value={item.aircraftId}>{item.registrationNumber} · {item.model} · {item.capacity} seats</option>)}</select></FormField>
          {editing && <FormField label="Status"><select className="field" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>{FLIGHT_STATUSES.map((status) => <option key={status}>{status}</option>)}</select></FormField>}
          <FormField label="Source airport"><select className="field" required value={form.sourceAirportId} onChange={(e) => setForm({ ...form, sourceAirportId: e.target.value })}><option value="">Select airport</option>{airports.map((airport) => <option disabled={getAirportId(airport) == null} key={`${airport.iataCode}-${getAirportId(airport)}`} value={getAirportId(airport) ?? ''}>{airport.iataCode} · {airport.airportName}</option>)}</select></FormField>
          <FormField label="Destination airport"><select className="field" required value={form.destinationAirportId} onChange={(e) => setForm({ ...form, destinationAirportId: e.target.value })}><option value="">Select airport</option>{airports.map((airport) => <option disabled={getAirportId(airport) == null} key={`${airport.iataCode}-${getAirportId(airport)}`} value={getAirportId(airport) ?? ''}>{airport.iataCode} · {airport.airportName}</option>)}</select></FormField>
          <FormField label="Departure"><input className="field" type="datetime-local" required value={form.departureTime} onChange={(e) => setForm({ ...form, departureTime: e.target.value })} /></FormField>
          <FormField label="Arrival"><input className="field" type="datetime-local" required value={form.arrivalTime} onChange={(e) => setForm({ ...form, arrivalTime: e.target.value })} /></FormField>
          <div className="sm:col-span-2"><FormField label="Base price (INR)"><input className="field" type="number" min="1" step="0.01" required value={form.basePrice} onChange={(e) => setForm({ ...form, basePrice: e.target.value })} /></FormField></div>
          <div className="sm:col-span-2 flex justify-end gap-3 pt-2"><Button variant="secondary" onClick={() => setModalOpen(false)}>Cancel</Button><Button type="submit" disabled={saving}>{saving ? 'Saving…' : 'Save flight'}</Button></div>
        </form>
      </Modal>

      <ConfirmDialog
        open={Boolean(action)} onClose={() => setAction(null)} onConfirm={confirmAction}
        title={action?.type === 'cancel' ? 'Cancel flight?' : 'Delete flight?'}
        message={action?.type === 'cancel' ? 'Backend flight cancellation also cancels associated bookings and releases their seats. No refund flow is implemented.' : 'The backend rejects deletion when bookings exist for this flight.'}
        confirmLabel={action?.type === 'cancel' ? 'Cancel flight' : 'Delete flight'} danger loading={saving}
      />
    </div>
  )
}
