import api from './axios'

export const flightApi = {
  search: ({ sourceAirportCode, destinationAirportCode, departureDate }) =>
    api.get('/flights/search', {
      params: { sourceAirportCode, destinationAirportCode, departureDate },
    }),
  getAll: () => api.get('/flights/'),
  getById: (flightId) => api.get(`/flights/${flightId}`),
  getByNumber: (flightNumber) => api.get(`/flights/number/${flightNumber}`),
}
