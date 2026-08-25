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
import { getApiErrorMessage } from '../../utils/errors'

const emptyForm = { airportName: '', city: '', state: '', country: '', iataCode: '', terminalCount: 1 }
const airportId = (airport) => airport?.id ?? airport?.airportId ?? null

export default function AdminAirportsPage() {
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(emptyForm)
  const [saving, setSaving] = useState(false)
  const [deleteTarget, setDeleteTarget] = useState(null)

  const load = useCallback(async () => {
    setLoading(true)
    try { const response = await adminApi.airports.list(); setRows(response.data || []) }
    catch (err) { setError(getApiErrorMessage(err, 'Unable to load airports.')) }
    finally { setLoading(false) }
  }, [])
  useEffect(() => { load() }, [load])

  const missingIds = useMemo(() => rows.some((row) => airportId(row) == null), [rows])

  const openCreate = () => { setEditing(null); setForm(emptyForm); setModalOpen(true) }
  const openEdit = (row) => {
    if (airportId(row) == null) return
    setEditing(row)
    setForm({ airportName: row.airportName || '', city: row.city || '', state: row.state || '', country: row.country || '', iataCode: row.iataCode || '', terminalCount: row.terminalCount || 1 })
    setModalOpen(true)
  }

  const save = async (event) => {
    event.preventDefault(); setSaving(true); setError('')
    try {
      if (editing) {
        await adminApi.airports.update(airportId(editing), { airportName: form.airportName, city: form.city, state: form.state, country: form.country, terminalCount: Number(form.terminalCount) })
      } else {
        await adminApi.airports.create({ ...form, iataCode: form.iataCode.toUpperCase(), terminalCount: Number(form.terminalCount) })
      }
      setModalOpen(false); await load()
    } catch (err) { setError(getApiErrorMessage(err, 'Unable to save airport.')) }
    finally { setSaving(false) }
  }

  const remove = async () => {
    setSaving(true)
    try { await adminApi.airports.remove(airportId(deleteTarget)); setDeleteTarget(null); await load() }
    catch (err) { setError(getApiErrorMessage(err, 'Unable to delete airport.')); setDeleteTarget(null) }
    finally { setSaving(false) }
  }

  const columns = [
    { key: 'iataCode', label: 'IATA', render: (row) => <span className="font-bold text-brand-700">{row.iataCode}</span> },
    { key: 'airportName', label: 'Airport', render: (row) => <div><p className="font-semibold text-ink">{row.airportName}</p><p className="text-xs text-slate-500">{row.city}, {row.state}</p></div> },
    { key: 'country', label: 'Country' },
    { key: 'terminalCount', label: 'Terminals' },
    { key: 'actions', label: 'Actions', render: (row) => {
      const id = airportId(row)
      return <div className="flex gap-2"><Button size="sm" variant="secondary" disabled={id == null} onClick={() => openEdit(row)}>Edit</Button><Button size="sm" variant="ghost" disabled={id == null} onClick={() => setDeleteTarget(row)}>Delete</Button></div>
    } },
  ]

  return (
    <div>
      <PageHeader eyebrow="Admin" title="Airports" description="Airport create/update/delete operations match the backend DTOs; IATA code is create-only." actions={<Button onClick={openCreate}>Add airport</Button>} />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}
      {missingIds && <Alert type="warning" className="mb-5" title="Backend airport ID limitation">One or more AirportResponseDto objects did not expose an identifier. Edit/delete is disabled for those rows rather than guessing an ID.</Alert>}
      {loading ? <LoadingState label="Loading airports…" /> : <AdminTable columns={columns} rows={rows} getKey={(row, index) => airportId(row) ?? `${row.iataCode}-${index}`} />}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editing ? 'Edit airport' : 'Add airport'}>
        <form onSubmit={save} className="grid gap-4 sm:grid-cols-2">
          <FormField label="Airport name"><input className="field" required value={form.airportName} onChange={(e) => setForm({ ...form, airportName: e.target.value })} /></FormField>
          {!editing && <FormField label="IATA code" hint="Exactly 3 uppercase letters"><input className="field uppercase" required pattern="[A-Z]{3}" maxLength="3" value={form.iataCode} onChange={(e) => setForm({ ...form, iataCode: e.target.value.toUpperCase().replace(/[^A-Z]/g, '').slice(0, 3) })} /></FormField>}
          <FormField label="City"><input className="field" required value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} /></FormField>
          <FormField label="State"><input className="field" required value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })} /></FormField>
          <FormField label="Country"><input className="field" required value={form.country} onChange={(e) => setForm({ ...form, country: e.target.value })} /></FormField>
          <FormField label="Terminal count"><input className="field" type="number" min="1" required value={form.terminalCount} onChange={(e) => setForm({ ...form, terminalCount: e.target.value })} /></FormField>
          <div className="sm:col-span-2 flex justify-end gap-3 pt-2"><Button variant="secondary" onClick={() => setModalOpen(false)}>Cancel</Button><Button type="submit" disabled={saving}>{saving ? 'Saving…' : 'Save airport'}</Button></div>
        </form>
      </Modal>
      <ConfirmDialog open={Boolean(deleteTarget)} onClose={() => setDeleteTarget(null)} onConfirm={remove} title="Delete airport?" message="The backend rejects deletion when the airport is referenced by a flight." confirmLabel="Delete" danger loading={saving} />
    </div>
  )
}
