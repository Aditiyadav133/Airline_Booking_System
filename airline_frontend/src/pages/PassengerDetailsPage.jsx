import { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { bookingApi } from '../api/bookingApi'
import { flightApi } from '../api/flightApi'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import LoadingState from '../components/common/LoadingState'
import PageHeader from '../components/common/PageHeader'
import BookingProgress from '../components/booking/BookingProgress'
import BookingSummary from '../components/booking/BookingSummary'
import PassengerFormCard from '../components/booking/PassengerFormCard'
import { getApiErrorMessage } from '../utils/errors'

export default function PassengerDetailsPage() {
  const { bookingId } = useParams()
  const navigate = useNavigate()
  const [booking, setBooking] = useState(null)
  const [flight, setFlight] = useState(null)
  const [forms, setForms] = useState([])
  const [formErrors, setFormErrors] = useState([])
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [submitted, setSubmitted] = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const bookingResponse = await bookingApi.getDetails(bookingId)
      const details = bookingResponse.data
      setBooking(details)
      const flightResponse = await flightApi.getById(details.flightId)
      setFlight(flightResponse.data)
      const seats = details.seats || []
      const complete = (details.passengers || []).length === seats.length && seats.length > 0
      setSubmitted(complete)
      if (!complete) {
        setForms(seats.map((seat) => ({ firstName: '', lastName: '', age: '', gender: '', bookingSeatId: seat.bookingSeatId })))
      }
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to load booking details.'))
    } finally {
      setLoading(false)
    }
  }, [bookingId])

  useEffect(() => { load() }, [load])

  const seats = booking?.seats || []
  const passengerCount = seats.length
  const canContinue = submitted && booking?.bookingStatus === 'PENDING'

  const updateForm = (index, next) => {
    setForms((current) => current.map((form, position) => position === index ? next : form))
    setFormErrors((current) => current.map((item, position) => position === index ? {} : item))
  }

  const validate = () => {
    const nextErrors = forms.map((form) => {
      const errors = {}
      if (!form.firstName.trim()) errors.firstName = 'First name is required.'
      if (!form.lastName.trim()) errors.lastName = 'Last name is required.'
      if (!form.age || Number(form.age) < 1) errors.age = 'Age must be at least 1.'
      if (!form.gender.trim()) errors.gender = 'Gender is required.'
      return errors
    })
    setFormErrors(nextErrors)
    return nextErrors.every((item) => Object.keys(item).length === 0)
  }

  const submit = async (event) => {
    event.preventDefault()
    if (!validate()) return
    setSubmitting(true)
    setError('')
    try {
      const payload = forms.map((form) => ({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        age: Number(form.age),
        gender: form.gender.trim(),
        bookingSeatId: form.bookingSeatId,
      }))
      await bookingApi.addPassengers(bookingId, payload)
      await load()
      setSubmitted(true)
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to save passenger details.'))
    } finally {
      setSubmitting(false)
    }
  }

  const existingSeatMap = useMemo(() => new Map(seats.map((seat) => [seat.bookingSeatId, seat.seatNumber])), [seats])

  if (loading) return <div className="page-wrap py-10"><LoadingState label="Loading booking seats…" fullPage /></div>

  return (
    <div className="page-wrap py-8 md:py-10">
      <BookingProgress current="Passengers" />
      <PageHeader eyebrow="Passenger details" title={`${passengerCount} passenger${passengerCount === 1 ? '' : 's'} for this booking`} description="Passenger count is determined by BookingSeat records returned by the backend." />
      {error && <Alert type="error" className="mb-5">{error}</Alert>}

      <div className="grid gap-6 xl:grid-cols-[minmax(0,1fr)_330px]">
        <section>
          {booking?.bookingStatus !== 'PENDING' && <Alert type="warning" className="mb-5">This booking is {booking?.bookingStatus}. Passenger entry is only meaningful while the booking is pending.</Alert>}

          {submitted ? (
            <div className="surface p-6">
              <Alert type="success" title="Passenger details saved">The backend already has one passenger assigned to each booking seat.</Alert>
              <div className="mt-5 divide-y divide-slate-100">
                {(booking.passengers || []).map((passenger, index) => (
                  <div key={passenger.passengerId || index} className="flex items-center justify-between gap-4 py-3 text-sm">
                    <div><p className="font-semibold text-ink">{passenger.firstName} {passenger.lastName}</p><p className="text-slate-500">Age {passenger.age} · {passenger.gender}</p></div>
                    <span className="rounded-lg bg-brand-50 px-3 py-1.5 font-bold text-brand-700">{existingSeatMap.get(passenger.bookingSeatId) || 'Seat'}</span>
                  </div>
                ))}
              </div>
              <Button className="mt-6 w-full sm:w-auto" size="lg" disabled={!canContinue} onClick={() => navigate(`/booking/${bookingId}/payment`)}>Continue to Payment</Button>
            </div>
          ) : (
            <form className="space-y-4" onSubmit={submit}>
              {forms.map((form, index) => <PassengerFormCard key={seats[index]?.bookingSeatId} index={index} seat={seats[index]} value={form} onChange={updateForm} errors={formErrors[index]} />)}
              <div className="sticky bottom-3 rounded-2xl border border-slate-200 bg-white/95 p-4 shadow-soft backdrop-blur">
                <Button type="submit" size="lg" disabled={submitting || !forms.length}>{submitting ? 'Saving passengers…' : 'Save Passenger Details'}</Button>
              </div>
            </form>
          )}
        </section>
        <div className="h-fit xl:sticky xl:top-24"><BookingSummary booking={booking} flight={flight} /></div>
      </div>
    </div>
  )
}
