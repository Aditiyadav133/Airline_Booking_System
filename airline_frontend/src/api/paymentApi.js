import api from './axios'

export const paymentApi = {
  createOrder: (bookingId) => api.post(`/payments/bookings/${bookingId}/order`),
  verify: (bookingId, payload) => api.post(`/payments/bookings/${bookingId}/verify`, payload),
}
