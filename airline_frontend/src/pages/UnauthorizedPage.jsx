import { Link } from 'react-router-dom'
import Button from '../components/common/Button'

export default function UnauthorizedPage() {
  return (
    <div className="page-wrap py-20 text-center">
      <p className="text-sm font-bold uppercase tracking-[0.2em] text-red-500">403</p>
      <h1 className="mt-3 text-4xl font-bold tracking-tight text-ink">Admin access required</h1>
      <p className="mx-auto mt-3 max-w-lg text-slate-600">This frontend route is hidden from customer accounts. Spring Security remains the authoritative backend boundary.</p>
      <Link to="/"><Button className="mt-6">Return home</Button></Link>
    </div>
  )
}
