import { rawApi } from './axios'

export const authApi = {
  login: (payload) => rawApi.post('/auth/login', payload),
  register: (payload) => rawApi.post('/auth/register', payload),
  refresh: () => rawApi.post('/auth/refresh'),
  logout: () => rawApi.post('/auth/logout'),
}
