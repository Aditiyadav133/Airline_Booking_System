import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import FormField from '../components/common/FormField'
import { useAuth } from '../context/AuthContext'
import { getApiErrorMessage } from '../utils/errors'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '', phoneNumber: '' })
  const [errors, setErrors] = useState({})
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const validate = () => {
    const next = {}
    if (!form.firstName.trim()) next.firstName = 'First name is required.'
    if (form.firstName.length > 50) next.firstName = 'Maximum 50 characters.'
    if (form.lastName.length > 50) next.lastName = 'Maximum 50 characters.'
    if (!/^\S+@\S+\.\S+$/.test(form.email)) next.email = 'Enter a valid email address.'
    if (form.password.length < 8 || form.password.length > 20) next.password = 'Password must be 8–20 characters.'
    if (!/^[6-9]\d{9}$/.test(form.phoneNumber)) next.phoneNumber = 'Enter a valid 10-digit Indian mobile number.'
    setErrors(next)
    return Object.keys(next).length === 0
  }

  const submit = async (event) => {
    event.preventDefault()
    if (!validate()) return
    setError('')
    setLoading(true)
    try {
      await register(form)
      navigate('/login', { replace: true, state: { registrationComplete: true } })
    } catch (err) {
      setError(getApiErrorMessage(err, 'Registration failed.'))
    } finally {
      setLoading(false)
    }
  }

  const update = (key, value) => {
    setForm((current) => ({ ...current, [key]: value }))
    setErrors((current) => ({ ...current, [key]: undefined }))
  }

  return (
    <div className="page-wrap py-12">
      <div className="mx-auto max-w-2xl">
        <div className="mb-7 text-center">
          <p className="text-xs font-bold uppercase tracking-[0.18em] text-brand-600">Customer account</p>
          <h1 className="mt-2 text-3xl font-bold tracking-tight text-ink">Create your account</h1>
          <p className="mt-2 text-sm text-slate-500">Registration creates a CUSTOMER account as defined by the backend.</p>
        </div>
        <form className="surface p-6" onSubmit={submit}>
          {error && <Alert type="error" className="mb-5">{error}</Alert>}
          <div className="grid gap-4 sm:grid-cols-2">
            <FormField label="First name" error={errors.firstName}><input className="field" value={form.firstName} onChange={(e) => update('firstName', e.target.value)} /></FormField>
            <FormField label="Last name" error={errors.lastName}><input className="field" value={form.lastName} onChange={(e) => update('lastName', e.target.value)} /></FormField>
            <FormField label="Email" error={errors.email}><input className="field" type="email" value={form.email} onChange={(e) => update('email', e.target.value)} /></FormField>
            <FormField label="Phone number" error={errors.phoneNumber}><input className="field" inputMode="numeric" maxLength="10" value={form.phoneNumber} onChange={(e) => update('phoneNumber', e.target.value.replace(/\D/g, '').slice(0, 10))} /></FormField>
            <div className="sm:col-span-2"><FormField label="Password" error={errors.password} hint="8–20 characters"><input className="field" type="password" value={form.password} onChange={(e) => update('password', e.target.value)} /></FormField></div>
          </div>
          <Button className="mt-6 w-full" type="submit" size="lg" disabled={loading}>{loading ? 'Creating account…' : 'Create account'}</Button>
          <p className="mt-4 text-center text-sm text-slate-500">Already registered? <Link className="font-semibold text-brand-700 hover:underline" to="/login">Login</Link></p>
        </form>
      </div>
    </div>
  )
}
