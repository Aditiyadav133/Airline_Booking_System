import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import LoadingState from '../components/common/LoadingState'

export default function AdminRoute({ children }) {
  const { status, isAuthenticated, isAdmin } = useAuth()
  if (status === 'checking') return <LoadingState label="Checking access…" fullPage />
  if (!isAuthenticated) return <Navigate to="/login" replace />
  if (!isAdmin) return <Navigate to="/unauthorized" replace />
  return children
}
