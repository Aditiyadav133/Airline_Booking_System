import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import LoadingState from '../components/common/LoadingState'

export default function ProtectedRoute({ children }) {
  const { status, isAuthenticated } = useAuth()
  const location = useLocation()

  if (status === 'checking') return <LoadingState label="Restoring your session…" fullPage />
  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: `${location.pathname}${location.search}` }} />
  }
  return children
}
