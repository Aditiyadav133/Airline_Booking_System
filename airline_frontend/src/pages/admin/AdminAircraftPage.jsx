import { useCallback, useEffect, useState } from 'react'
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
import { AIRCRAFT_STATUSES } from '../../utils/constants'
import { getApiErrorMessage } from '../../utils/errors'

const emptyForm = { registrationNumber: '', model: '', capacity: 6, status: 'ACTIVE', airlineId: '' }

export default function AdminAircraftPage() {
  const [rows, setRows] = useState([])
  const [airlines, setAirlines] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const [saving, setSaving] = useState(false)
  const [deleteTarget, setDeleteTarget] = useState(null)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const [aircraftResponse, airlineResponse] = await Promise.all([adminApi.aircraft.list(), adminApi.airlines.list()])
      setRows(aircraftResponse.data || [])
      setAirlines(airlineResponse.data || [])
    } catch (err) { setError(getApiErrorMessage(err, 'Unable to load aircraft.')) }
    finally { setLoading(false) }
  }, [])
  useEffect(() => { load() }, [load])

  const openCreate = () => { setEditing(null); setForm({ ...emptyForm, airlineId: airlines[0]?.airlineId || '' }); setModalOpen(true) }
  const openEdit = (row) => { setEditing(row); setForm({ registrationNumber: row.registrationNumber || '', model: row.model || '', capacity: row.capacity || 1, status: row.status || 'ACTIVE', airlineId: row.airlineId || '' }); setModalOpen(true) }

  const save = async (event) => {
    event.preventDefault(); setSaving(true); setError('')
    try {
      if (editing) await adminApi.aircraft.update(editing.aircraftId, { model: form.model, capacity: Number(form.capacity), status: form.status })
      else await adminApi.aircraft.create({ registrationNumber: form.registrationNumber, model: form.model, capacity: Number(form.capacity), status: form.status, airlineId: Number(form.airlineId) })
      setModalOpen(false); await load()
    } catch (err) { setError(getApiErrorMessage(err, 'Unable to save aircraft.')) }
    finally { setSaving(false) }
  }

  const remove = async () => {
    setSaving(true)
    try { await adminApi.aircraft.remove(deleteTarget.aircraftId); setDeleteTarget(null); await load() }
    catch (err) { setError(getApiErrorMessage(err, 'Unable to delete aircraft.')); setDeleteTarget(null) }
    finally { setSaving(false) }
  }

  const columns = [
    { key: 'registrationNumber', label: 'Registration', render: (row) => <span className="font-semibold text-ink">{row.registrationNumber}</span> },
    { key: 'model', label: 'Model' },
    { key: 'airlineName', label: 'Airline' },
    { key: 'capacity', label: 'Capacity' },
    { key: 'status', label: 'Status', render: (row) => <StatusBadge value={row.status} /> },
    { key: 'actions', label: 'Actions', render: (row) => <div className="flex gap-2"><Button size="sm" variant="secondary" onClick={() => openEdit(row)}>Edit</Button><Button size="sm" variant="ghost" onClick={() => setDeleteTarget(row)}>Delete</Button></div> },
  ]

  return (
    <div>
      <PageHeader eyebrow="Admin" title="Aircraft" description="Aircraft status values are ACTIVE, MAINTENANCE and RETIRED exactly as defined by the backend." actions={<Button onClick={openCreate}>Add aircraft</Button>} />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}
      <Alert type="info" className="mb-5">The aircraft DTO allows any positive capacity, but the current flight seat generator requires capacity divisible by 6 when a flight is created.</Alert>
      {loading ? <LoadingState label="Loading aircraft…" /> : <AdminTable columns={columns} rows={rows} getKey={(row) => row.aircraftId} />}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editing ? 'Edit aircraft' : 'Add aircraft'}>
        <form onSubmit={save} className="grid gap-4 sm:grid-cols-2">
          {!editing && <FormField label="Registration number"><input className="field" required value={form.registrationNumber} onChange={(e) => setForm({ ...form, registrationNumber: e.target.value })} /></FormField>}
          <FormField label="Model"><input className="field" required value={form.model} onChange={(e) => setForm({ ...form, model: e.target.value })} /></FormField>
          <FormField label="Capacity"><input className="field" type="number" min="1" required value={form.capacity} onChange={(e) => setForm({ ...form, capacity: e.target.value })} /></FormField>
          <FormField label="Status"><select className="field" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>{AIRCRAFT_STATUSES.map((status) => <option key={status}>{status}</option>)}</select></FormField>
          {!editing && <div className="sm:col-span-2"><FormField label="Airline"><select className="field" required value={form.airlineId} onChange={(e) => setForm({ ...form, airlineId: e.target.value })}><option value="">Select airline</option>{airlines.map((airline) => <option key={airline.airlineId} value={airline.airlineId}>{airline.airlineName} ({airline.airlineCode})</option>)}</select></FormField></div>}
          <div className="sm:col-span-2 flex justify-end gap-3 pt-2"><Button variant="secondary" onClick={() => setModalOpen(false)}>Cancel</Button><Button type="submit" disabled={saving}>{saving ? 'Saving…' : 'Save aircraft'}</Button></div>
        </form>
      </Modal>
      <ConfirmDialog open={Boolean(deleteTarget)} onClose={() => setDeleteTarget(null)} onConfirm={remove} title="Delete aircraft?" message="The backend can reject deletion when the aircraft is referenced by flights." confirmLabel="Delete" danger loading={saving} />
    </div>
  )
}
