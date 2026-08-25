import api from './axios'

export const userApi = {
  async getMyProfile(userId) {
    // The user's local backend reportedly includes /api/users/me, while the uploaded ZIP does not.
    // Prefer /me; safely fall back to the uploaded source's /users/{id} endpoint.
    try {
      return await api.get('/users/me')
    } catch (error) {
      if (!userId || error?.response?.status === 401 || error?.response?.status === 403) throw error
      return api.get(`/users/${userId}`)
    }
  },
  update: (userId, payload) => api.put(`/users/${userId}`, payload),
}
