import { BOOKING_INTENT_KEY } from './constants'

export function saveBookingIntent(intent) {
  sessionStorage.setItem(BOOKING_INTENT_KEY, JSON.stringify(intent))
}

export function getBookingIntent() {
  try {
    return JSON.parse(sessionStorage.getItem(BOOKING_INTENT_KEY) || 'null')
  } catch {
    return null
  }
}

export function clearBookingIntent() {
  sessionStorage.removeItem(BOOKING_INTENT_KEY)
}
