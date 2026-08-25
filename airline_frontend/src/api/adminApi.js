import api from './axios'

export const adminApi = {
  airlines: {
    list: () => api.get('/airlines/'),
    create: (payload) => api.post('/airlines/', payload),
    update: (id, payload) => api.put(`/airlines/${id}`, payload),
    remove: (id) => api.delete(`/airlines/${id}`),
  },
  airports: {
    list: () => api.get('/airports/'),
    create: (payload) => api.post('/airports/', payload),
    update: (id, payload) => api.put(`/airports/${id}`, payload),
    remove: (id) => api.delete(`/airports/${id}`),
  },
  aircraft: {
    list: () => api.get('/aircraft/'),
    create: (payload) => api.post('/aircraft/', payload),
    update: (id, payload) => api.put(`/aircraft/${id}`, payload),
    remove: (id) => api.delete(`/aircraft/${id}`),
  },
  flights: {
    list: () => api.get('/flights/'),
    create: (payload) => api.post('/flights/', payload),
    update: (id, payload) => api.put(`/flights/${id}`, payload),
    cancel: (id) => api.patch(`/flights/${id}/cancel`),
    remove: (id) => api.delete(`/flights/${id}`),
  },
  bookings: {
    list: (params) => api.get('/admin/bookings', { params }),
    cancelPending: (id) => api.delete(`/admin/bookings/${id}`),
  },
}
