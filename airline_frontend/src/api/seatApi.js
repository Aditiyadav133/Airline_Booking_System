import api from './axios'

export const seatApi = {
  getByFlight: (flightId) => api.get(`/flights/${flightId}/seats`),
}
