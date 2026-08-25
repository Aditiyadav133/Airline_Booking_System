import api from './axios'

export const airportApi = {
  list: () => api.get('/airports/'),
  getById: (id) => api.get(`/airports/${id}`),
}
