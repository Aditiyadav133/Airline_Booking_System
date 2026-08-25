import api from './axios'

export const bookingApi = {
  create: (payload) => api.post('/bookings/', payload),
  getDetails: (bookingId) => api.get(`/bookings/${bookingId}`),
  addPassengers: (bookingId, passengers) => api.post(`/bookings/${bookingId}/passengers`, passengers),
  getMine: (params) => api.get('/bookings/my', { params }),
  cancelMine: (bookingId) => api.put(`/bookings/${bookingId}/cancel`),
}
