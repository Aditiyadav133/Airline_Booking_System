import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import FormField from '../components/common/FormField'
import { useAuth } from '../context/AuthContext'
import { getApiErrorMessage } from '../utils/errors'
import { getBookingIntent } from '../utils/bookingIntent'

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      await login(form)
      const bookingIntent = getBookingIntent()
      const destination = location.state?.from || bookingIntent?.returnTo || '/'
      navigate(destination, { replace: true })
    } catch (err) {
      setError(getApiErrorMessage(err, 'Login failed. Check your credentials and try again.'))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="page-wrap py-12">
      <div className="mx-auto max-w-md">
        <div className="mb-7 text-center">
          <p className="text-xs font-bold uppercase tracking-[0.18em] text-brand-600">Welcome back</p>
          <h1 className="mt-2 text-3xl font-bold tracking-tight text-ink">Sign in to continue</h1>
          <p className="mt-2 text-sm text-slate-500">Booking actions require an authenticated backend session.</p>
        </div>
        <form className="surface space-y-4 p-6" onSubmit={submit}>
          {location.state?.registrationComplete && <Alert type="success">Account created successfully. Sign in with your new credentials.</Alert>}
          {error && <Alert type="error">{error}</Alert>}
          <FormField label="Email">
            <input className="field" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} autoComplete="email" />
          </FormField>
          <FormField label="Password">
            <input className="field" type="password" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} autoComplete="current-password" />
          </FormField>
          <Button className="w-full" type="submit" size="lg" disabled={loading}>{loading ? 'Signing in…' : 'Login'}</Button>
          <p className="text-center text-sm text-slate-500">New here? <Link className="font-semibold text-brand-700 hover:underline" to="/register">Create an account</Link></p>
        </form>
      </div>
    </div>
  )
}
