export function getApiErrorMessage(error, fallback = 'Something went wrong. Please try again.') {
  if (!error) return fallback
  if (!error.response) return 'Unable to reach the server. Check your connection and backend availability.'

  const data = error.response.data
  if (typeof data === 'string' && data.trim()) return data
  if (data?.message) return data.message

  if (data && typeof data === 'object' && !Array.isArray(data)) {
    const messages = Object.entries(data)
      .filter(([, value]) => typeof value === 'string')
      .map(([field, value]) => `${field}: ${value}`)
    if (messages.length) return messages.join(' · ')
  }

  const statusMessages = {
    400: 'The request is invalid. Please check the entered information.',
    401: 'Authentication is required or your session has expired.',
    403: 'You do not have permission to perform this action.',
    404: 'The requested resource was not found.',
    409: 'The request conflicts with the latest server state.',
    500: 'The server could not complete the request.',
  }
  return statusMessages[error.response.status] || fallback
}

export function isAuthError(error) {
  return Boolean(error?.authRequired) || error?.response?.status === 401 || error?.response?.status === 403
}

