import axios from 'axios'
import { clearAccessToken, getAccessToken, setAccessToken } from '../utils/tokenStore'

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'

export const rawApi = axios.create({
  baseURL,
  withCredentials: true,
  timeout: 20000,
})

const api = axios.create({
  baseURL,
  withCredentials: true,
  timeout: 20000,
})

let refreshPromise = null

api.interceptors.request.use((config) => {
  const token = getAccessToken()
  if (token && !config.skipAuth) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config

    if (!original || error.response?.status !== 401 || original._retry || original.skipAuthRefresh) {
      return Promise.reject(error)
    }

    original._retry = true

    try {
      if (!refreshPromise) {
        refreshPromise = rawApi
          .post('/auth/refresh')
          .then((response) => {
            const token = response.data?.accessToken
            if (!token) throw new Error('Refresh response did not contain an access token')
            setAccessToken(token)
            return token
          })
          .finally(() => {
            refreshPromise = null
          })
      }

      const token = await refreshPromise
      original.headers = original.headers || {}
      original.headers.Authorization = `Bearer ${token}`
      return api(original)
    } catch (refreshError) {
      refreshError.authRequired = true
      refreshError.originalStatus = 401
      clearAccessToken()
      if (typeof window !== 'undefined') {
        window.dispatchEvent(new CustomEvent('auth:expired'))
      }
      return Promise.reject(refreshError)
    }
  },
)

export default api
