import { NavLink, Outlet } from 'react-router-dom'

const items = [
  ['/admin', 'Overview'],
  ['/admin/airlines', 'Airlines'],
  ['/admin/airports', 'Airports'],
  ['/admin/aircraft', 'Aircraft'],
  ['/admin/flights', 'Flights'],
  ['/admin/bookings', 'Bookings'],
]

export default function AdminLayout() {
  return (
    <div className="page-wrap py-7 md:py-10">
      <div className="grid gap-6 lg:grid-cols-[220px_minmax(0,1fr)]">
        <aside className="h-fit rounded-2xl border border-slate-200 bg-white p-3 lg:sticky lg:top-24">
          <p className="px-3 pb-2 pt-1 text-xs font-bold uppercase tracking-[0.18em] text-slate-400">Administration</p>
          <nav className="flex gap-1 overflow-x-auto lg:flex-col">
            {items.map(([to, label]) => (
              <NavLink
                key={to}
                to={to}
                end={to === '/admin'}
                className={({ isActive }) => `whitespace-nowrap rounded-xl px-3 py-2.5 text-sm font-semibold transition ${isActive ? 'bg-brand-600 text-white' : 'text-slate-600 hover:bg-slate-100 hover:text-ink'}`}
              >
                {label}
              </NavLink>
            ))}
          </nav>
        </aside>
        <section className="min-w-0"><Outlet /></section>
      </div>
    </div>
  )
}
