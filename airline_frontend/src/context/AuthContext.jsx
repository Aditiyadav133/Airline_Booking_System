import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api/authApi'
import { userApi } from '../api/userApi'
import { clearAccessToken, setAccessToken, subscribeToAccessToken } from '../utils/tokenStore'
import { userFromToken } from '../utils/jwt'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [status, setStatus] = useState('checking')
  const [identity, setIdentity] = useState(null)
  const [profile, setProfile] = useState(null)

  const applyToken = useCallback((token) => {
    if (!token) {
      setIdentity(null)
      setProfile(null)
      return null
    }
    const nextIdentity = userFromToken(token)
    setIdentity(nextIdentity)
    return nextIdentity
  }, [])

  const loadProfile = useCallback(async (currentIdentity) => {
    if (!currentIdentity?.userId) return null
    try {
      const response = await userApi.getMyProfile(currentIdentity.userId)
      setProfile(response.data)
      return response.data
    } catch {
      return null
    }
  }, [])

  const bootstrap = useCallback(async () => {
    setStatus('checking')
    try {
      const response = await authApi.refresh()
      const token = response.data?.accessToken
      if (!token) throw new Error('No access token returned')
      setAccessToken(token)
      const currentIdentity = applyToken(token)
      setStatus('authenticated')
      await loadProfile(currentIdentity)
    } catch {
      clearAccessToken()
      setIdentity(null)
      setProfile(null)
      setStatus('anonymous')
    }
  }, [applyToken, loadProfile])

  useEffect(() => {
    bootstrap()
  }, [bootstrap])

  useEffect(() => subscribeToAccessToken((token) => {
    if (token) {
      applyToken(token)
      setStatus('authenticated')
    }
  }), [applyToken])

  useEffect(() => {
    const onExpired = () => {
      clearAccessToken()
      setIdentity(null)
      setProfile(null)
      setStatus('anonymous')
    }
    window.addEventListener('auth:expired', onExpired)
    return () => window.removeEventListener('auth:expired', onExpired)
  }, [])

  const login = useCallback(async (credentials) => {
    const response = await authApi.login(credentials)
    const token = response.data?.accessToken
    if (!token) throw new Error('Login response did not contain an access token')
    setAccessToken(token)
    const currentIdentity = applyToken(token)
    setStatus('authenticated')
    await loadProfile(currentIdentity)
    return currentIdentity
  }, [applyToken, loadProfile])

  const register = useCallback(async (payload) => {
    const response = await authApi.register(payload)
    return response.data
  }, [])

  const logout = useCallback(async () => {
    try {
      await authApi.logout()
    } finally {
      clearAccessToken()
      setIdentity(null)
      setProfile(null)
      setStatus('anonymous')
    }
  }, [])

  const refreshProfile = useCallback(() => loadProfile(identity), [identity, loadProfile])

  const value = useMemo(() => ({
    status,
    isAuthenticated: status === 'authenticated',
    identity,
    profile,
    user: profile || identity,
    role: profile?.role || identity?.role || null,
    isAdmin: (profile?.role || identity?.role) === 'ADMIN',
    login,
    register,
    logout,
    refreshProfile,
    setProfile,
  }), [status, identity, profile, login, register, logout, refreshProfile])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const value = useContext(AuthContext)
  if (!value) throw new Error('useAuth must be used inside AuthProvider')
  return value
}
