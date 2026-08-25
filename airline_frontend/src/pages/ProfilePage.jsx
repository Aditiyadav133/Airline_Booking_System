import { useEffect, useState } from 'react'
import { userApi } from '../api/userApi'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import FormField from '../components/common/FormField'
import LoadingState from '../components/common/LoadingState'
import PageHeader from '../components/common/PageHeader'
import StatusBadge from '../components/common/StatusBadge'
import { useAuth } from '../context/AuthContext'
import { getApiErrorMessage } from '../utils/errors'

export default function ProfilePage() {
  const { identity, profile, refreshProfile, setProfile } = useAuth()
  const [form, setForm] = useState({ firstName: '', lastName: '', phoneNumber: '' })
  const [loading, setLoading] = useState(!profile)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    let active = true
    const initialize = async () => {
      let current = profile
      if (!current) {
        setLoading(true)
        current = await refreshProfile()
      }
      if (active && current) {
        setForm({ firstName: current.firstName || '', lastName: current.lastName || '', phoneNumber: current.phoneNumber || '' })
      }
      if (active) setLoading(false)
    }
    initialize()
    return () => { active = false }
  }, [profile, refreshProfile])

  const submit = async (event) => {
    event.preventDefault()
    setSaving(true)
    setError('')
    setSuccess('')
    try {
      const userId = profile?.userId || identity?.userId
      const response = await userApi.update(userId, form)
      setProfile(response.data)
      setSuccess('Profile updated successfully.')
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to update your profile.'))
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <div className="page-wrap py-10"><LoadingState label="Loading profile…" fullPage /></div>

  return (
    <div className="page-wrap py-8 md:py-10">
      <PageHeader eyebrow="Account" title="Profile" description="Manage your personal information and keep your account details up to date." />
      <div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_320px]">
        <form className="surface p-6" onSubmit={submit}>
          {error && <Alert type="error" className="mb-5">{error}</Alert>}
          {success && <Alert type="success" className="mb-5">{success}</Alert>}
          <div className="grid gap-4 sm:grid-cols-2">
            <FormField label="First name"><input className="field" required maxLength="50" value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} /></FormField>
            <FormField label="Last name"><input className="field" maxLength="50" value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} /></FormField>
            <div className="sm:col-span-2"><FormField label="Phone number" hint="10-digit Indian mobile number"><input className="field" required pattern="[6-9][0-9]{9}" maxLength="10" value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value.replace(/\D/g, '').slice(0, 10) })} /></FormField></div>
          </div>
          <Button className="mt-6" type="submit" disabled={saving}>{saving ? 'Saving…' : 'Save changes'}</Button>
        </form>
        <aside className="surface h-fit p-5">
          <p className="text-xs font-bold uppercase tracking-[0.16em] text-slate-400">Account</p>
          <p className="mt-3 font-semibold text-ink">{profile?.email || identity?.email || '—'}</p>
          <div className="mt-3"><StatusBadge value={profile?.role || identity?.role} /></div>
          {profile && (
            <div className="mt-5 space-y-2 border-t border-slate-100 pt-4 text-sm">
              <div className="flex justify-between gap-3"><span className="text-slate-500">Enabled</span><strong>{profile.enabled ? 'Yes' : 'No'}</strong></div>
              <div className="flex justify-between gap-3"><span className="text-slate-500">Unlocked</span><strong>{profile.accountNonLocked ? 'Yes' : 'No'}</strong></div>
            </div>
          )}
        </aside>
      </div>
    </div>
  )
}
