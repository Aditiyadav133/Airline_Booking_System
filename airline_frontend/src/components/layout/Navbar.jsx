import { useState } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import Button from '../common/Button'

function navClass({ isActive }) {
  return `rounded-lg px-3 py-2 text-sm font-medium transition ${isActive ? 'bg-brand-50 text-brand-700' : 'text-slate-600 hover:bg-slate-100 hover:text-ink'}`
}

export default function Navbar() {
  const [open, setOpen] = useState(false)
  const { isAuthenticated, isAdmin, user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = async () => {
    await logout()
    setOpen(false)
    navigate('/')
  }

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200/90 bg-white/95 backdrop-blur">
      <div className="page-wrap flex h-16 items-center justify-between gap-4">
        <NavLink to="/" className="flex items-center gap-2 font-bold text-ink" onClick={() => setOpen(false)}>
          <span className="grid h-9 w-9 place-items-center rounded-xl bg-brand-600 text-white shadow-sm">A</span>
          <span className="text-lg tracking-tight">AeroBook</span>
        </NavLink>

        <nav className="hidden items-center gap-1 md:flex">
          <NavLink to="/" className={navClass}>Home</NavLink>
          <NavLink to="/flights" className={navClass}>Search Flights</NavLink>
          {isAuthenticated && <NavLink to="/my-bookings" className={navClass}>My Bookings</NavLink>}
          {isAdmin && <NavLink to="/admin" className={navClass}>Admin Dashboard</NavLink>}
          {isAuthenticated && <NavLink to="/profile" className={navClass}>Profile</NavLink>}
        </nav>

        <div className="hidden items-center gap-2 md:flex">
          {!isAuthenticated ? (
            <>
              <NavLink to="/login"><Button variant="ghost" size="sm">Login</Button></NavLink>
              <NavLink to="/register"><Button size="sm">Register</Button></NavLink>
            </>
          ) : (
            <>
              <span className="hidden text-xs text-slate-500 lg:inline">{user?.firstName || user?.email || 'Signed in'}</span>
              <Button variant="secondary" size="sm" onClick={handleLogout}>Logout</Button>
            </>
          )}
        </div>

        <button className="rounded-lg border border-slate-200 px-3 py-2 text-sm font-semibold text-slate-700 md:hidden" onClick={() => setOpen((value) => !value)} aria-expanded={open} aria-label="Toggle navigation">
          Menu
        </button>
      </div>

      {open && (
        <div className="border-t border-slate-200 bg-white md:hidden">
          <div className="page-wrap flex flex-col gap-1 py-3">
            <NavLink to="/" className={navClass} onClick={() => setOpen(false)}>Home</NavLink>
            <NavLink to="/flights" className={navClass} onClick={() => setOpen(false)}>Search Flights</NavLink>
            {isAuthenticated && <NavLink to="/my-bookings" className={navClass} onClick={() => setOpen(false)}>My Bookings</NavLink>}
            {isAdmin && <NavLink to="/admin" className={navClass} onClick={() => setOpen(false)}>Admin Dashboard</NavLink>}
            {isAuthenticated && <NavLink to="/profile" className={navClass} onClick={() => setOpen(false)}>Profile</NavLink>}
            <div className="mt-2 border-t border-slate-100 pt-3">
              {!isAuthenticated ? (
                <div className="flex gap-2">
                  <NavLink className="flex-1" to="/login" onClick={() => setOpen(false)}><Button className="w-full" variant="secondary">Login</Button></NavLink>
                  <NavLink className="flex-1" to="/register" onClick={() => setOpen(false)}><Button className="w-full">Register</Button></NavLink>
                </div>
              ) : <Button className="w-full" variant="secondary" onClick={handleLogout}>Logout</Button>}
            </div>
          </div>
        </div>
      )}
    </header>
  )
}
