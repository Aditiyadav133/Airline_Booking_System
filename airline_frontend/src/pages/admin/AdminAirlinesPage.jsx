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
import { getApiErrorMessage } from '../../utils/errors'

const emptyForm = { airlineName: '', airlineCode: '', country: '', email: '', logoUrl: '' }

export default function AdminAirlinesPage() {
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
    try {
      const response = await adminApi.airlines.list()
      setRows(response.data || [])
    } catch (err) { setError(getApiErrorMessage(err, 'Unable to load airlines.')) }
    finally { setLoading(false) }
  }, [])
  useEffect(() => { load() }, [load])

  const openCreate = () => { setEditing(null); setForm(emptyForm); setModalOpen(true) }
  const openEdit = (row) => { setEditing(row); setForm({ airlineName: row.airlineName || '', airlineCode: row.airlineCode || '', country: row.country || '', email: row.email || '', logoUrl: row.logoUrl || '' }); setModalOpen(true) }

  const save = async (event) => {
    event.preventDefault(); setSaving(true); setError('')
    try {
      if (editing) {
        await adminApi.airlines.update(editing.airlineId, { airlineName: form.airlineName, country: form.country, email: form.email, logoUrl: form.logoUrl || null })
      } else {
        await adminApi.airlines.create({ ...form, airlineCode: form.airlineCode.toUpperCase() })
      }
      setModalOpen(false); await load()
    } catch (err) { setError(getApiErrorMessage(err, 'Unable to save airline.')) }
    finally { setSaving(false) }
  }

  const remove = async () => {
    setSaving(true)
    try { await adminApi.airlines.remove(deleteTarget.airlineId); setDeleteTarget(null); await load() }
    catch (err) { setError(getApiErrorMessage(err, 'Unable to delete airline.')); setDeleteTarget(null) }
    finally { setSaving(false) }
  }

  const columns = [
    { key: 'code', label: 'Code', render: (row) => <span className="font-bold text-brand-700">{row.airlineCode}</span> },
    { key: 'name', label: 'Airline', render: (row) => <div><p className="font-semibold text-ink">{row.airlineName}</p><p className="text-xs text-slate-500">ID {row.airlineId}</p></div> },
    { key: 'country', label: 'Country' },
    { key: 'email', label: 'Email' },
    { key: 'actions', label: 'Actions', render: (row) => <div className="flex gap-2"><Button size="sm" variant="secondary" onClick={() => openEdit(row)}>Edit</Button><Button size="sm" variant="ghost" onClick={() => setDeleteTarget(row)}>Delete</Button></div> },
  ]

  return (
    <div>
      <PageHeader eyebrow="Admin" title="Airlines" description="Create, update and delete through the actual /api/airlines backend operations." actions={<Button onClick={openCreate}>Add airline</Button>} />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}
      {loading ? <LoadingState label="Loading airlines…" /> : <AdminTable columns={columns} rows={rows} getKey={(row) => row.airlineId} />}
      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editing ? 'Edit airline' : 'Add airline'}>
        <form onSubmit={save} className="grid gap-4 sm:grid-cols-2">
          <FormField label="Airline name"><input className="field" required value={form.airlineName} onChange={(e) => setForm({ ...form, airlineName: e.target.value })} /></FormField>
          {!editing && <FormField label="Airline code" hint="Exactly 2 uppercase letters"><input className="field uppercase" required pattern="[A-Z]{2}" maxLength="2" value={form.airlineCode} onChange={(e) => setForm({ ...form, airlineCode: e.target.value.toUpperCase().replace(/[^A-Z]/g, '').slice(0, 2) })} /></FormField>}
          <FormField label="Country"><input className="field" required value={form.country} onChange={(e) => setForm({ ...form, country: e.target.value })} /></FormField>
          <FormField label="Email"><input className="field" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></FormField>
          <div className="sm:col-span-2"><FormField label="Logo URL" hint="Optional backend field"><input className="field" type="url" value={form.logoUrl} onChange={(e) => setForm({ ...form, logoUrl: e.target.value })} /></FormField></div>
          <div className="sm:col-span-2 flex justify-end gap-3 pt-2"><Button variant="secondary" onClick={() => setModalOpen(false)}>Cancel</Button><Button type="submit" disabled={saving}>{saving ? 'Saving…' : 'Save airline'}</Button></div>
        </form>
      </Modal>
      <ConfirmDialog open={Boolean(deleteTarget)} onClose={() => setDeleteTarget(null)} onConfirm={remove} title="Delete airline?" message="The backend can reject deletion when the airline is still referenced by aircraft or flights." confirmLabel="Delete" danger loading={saving} />
    </div>
  )
}
