import { Link } from 'react-router-dom'
import Button from '../components/common/Button'

export default function NotFoundPage() {
  return (
    <div className="page-wrap py-20 text-center">
      <p className="text-sm font-bold uppercase tracking-[0.2em] text-brand-600">404</p>
      <h1 className="mt-3 text-4xl font-bold tracking-tight text-ink">Page not found</h1>
      <p className="mt-3 text-slate-600">The route you requested does not exist.</p>
      <Link to="/"><Button className="mt-6">Return home</Button></Link>
    </div>
  )
}
