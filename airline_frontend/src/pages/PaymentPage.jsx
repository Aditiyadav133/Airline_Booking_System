import { useCallback, useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { bookingApi } from '../api/bookingApi'
import { flightApi } from '../api/flightApi'
import { paymentApi } from '../api/paymentApi'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import LoadingState from '../components/common/LoadingState'
import PageHeader from '../components/common/PageHeader'
import BookingProgress from '../components/booking/BookingProgress'
import BookingSummary from '../components/booking/BookingSummary'
import { useAuth } from '../context/AuthContext'
import { getApiErrorMessage } from '../utils/errors'
import { formatCurrency } from '../utils/format'
import { loadRazorpay } from '../utils/razorpay'

export default function PaymentPage() {
  const { bookingId } = useParams()
  const navigate = useNavigate()
  const { user } = useAuth()
  const [booking, setBooking] = useState(null)
  const [flight, setFlight] = useState(null)
  const [loading, setLoading] = useState(true)
  const [creating, setCreating] = useState(false)
  const [verifying, setVerifying] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const bookingResponse = await bookingApi.getDetails(bookingId)
      const details = bookingResponse.data
      setBooking(details)
      const flightResponse = await flightApi.getById(details.flightId)
      setFlight(flightResponse.data)
    } catch (err) {
      setError(getApiErrorMessage(err, 'Unable to load payment information.'))
    } finally {
      setLoading(false)
    }
  }, [bookingId])

  useEffect(() => { load() }, [load])

  const startPayment = async () => {
    setCreating(true)
    setError('')
    setNotice('')
    try {
      const [orderResponse, sdkReady] = await Promise.all([
        paymentApi.createOrder(bookingId),
        loadRazorpay(),
      ])
      if (!sdkReady || !window.Razorpay) throw new Error('Razorpay Checkout could not be loaded.')

      const order = orderResponse.data
      const amountInPaise = Math.round(Number(order.amount) * 100)
      if (!Number.isFinite(amountInPaise) || amountInPaise <= 0) throw new Error('Backend returned an invalid payment amount.')

      const options = {
        key: order.razorpayKeyId,
        amount: amountInPaise,
        currency: order.currency,
        order_id: order.razorpayOrderId,
        name: 'AeroBook',
        description: `Booking #${order.bookingId}`,
        prefill: {
          name: [user?.firstName, user?.lastName].filter(Boolean).join(' '),
          email: user?.email || '',
          contact: user?.phoneNumber || '',
        },
        theme: { color: '#1764c2' },
        modal: {
          ondismiss: () => setNotice('Payment window closed. Your booking is not confirmed until backend payment verification succeeds.'),
        },
        handler: async (response) => {
          setVerifying(true)
          setError('')
          try {
            await paymentApi.verify(bookingId, {
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature,
            })
            navigate(`/booking/${bookingId}/confirmation`, { replace: true, state: { paymentVerified: true } })
          } catch (err) {
            setError(getApiErrorMessage(err, 'Payment was received by Razorpay but backend verification failed. Do not treat this booking as confirmed.'))
          } finally {
            setVerifying(false)
          }
        },
      }

      const checkout = new window.Razorpay(options)
      checkout.on('payment.failed', (response) => {
        const reason = response?.error?.description || 'Razorpay reported a payment failure.'
        setError(reason)
      })
      checkout.open()
    } catch (err) {
      setError(err.response ? getApiErrorMessage(err, 'Unable to create payment order.') : err.message || 'Unable to start payment.')
    } finally {
      setCreating(false)
    }
  }

  if (loading) return <div className="page-wrap py-10"><LoadingState label="Preparing payment…" fullPage /></div>

  const seats = booking?.seats || []
  const passengersComplete = booking && (booking.passengers || []).length === seats.length && seats.length > 0

  return (
    <div className="page-wrap py-8 md:py-10">
      <BookingProgress current="Payment" />
      <PageHeader eyebrow="Secure payment" title="Create and verify your payment" description="The backend creates the Razorpay order. The booking is confirmed only after backend signature verification." />
      {notice && <Alert type="warning" className="mb-5">{notice}</Alert>}
      {error && <Alert type="error" className="mb-5">{error}</Alert>}

      <div className="grid gap-6 xl:grid-cols-[minmax(0,1fr)_330px]">
        <section className="surface p-6">
          {booking?.bookingStatus === 'CONFIRMED' ? (
            <Alert type="success" title="Booking already confirmed">
              <Button className="mt-3" onClick={() => navigate(`/booking/${bookingId}/confirmation`)}>View confirmation</Button>
            </Alert>
          ) : !passengersComplete ? (
            <Alert type="warning" title="Passenger details are incomplete">
              Payment order creation is blocked by the backend until every booking seat has a passenger.
              <div className="mt-3"><Button variant="secondary" onClick={() => navigate(`/booking/${bookingId}/passengers`)}>Return to passengers</Button></div>
            </Alert>
          ) : (
            <>
              <div className="rounded-2xl border border-slate-200 bg-slate-50 p-5">
                <div className="flex items-center justify-between gap-4">
                  <div><p className="text-sm text-slate-500">Amount due</p><p className="mt-1 text-3xl font-bold tracking-tight text-ink">{formatCurrency(booking.totalAmount)}</p></div>
                  <span className="rounded-xl bg-white px-3 py-2 text-xs font-bold uppercase tracking-wider text-brand-700 shadow-sm">Razorpay</span>
                </div>
              </div>
              <div className="mt-5 space-y-3 text-sm leading-6 text-slate-600">
                <p>1. Clicking <strong>Create Payment</strong> calls the backend payment-order endpoint.</p>
                <p>2. Razorpay Checkout opens only with the backend-provided public key and order ID.</p>
                <p>3. A client-side success callback is followed by backend signature verification.</p>
              </div>
              <Button className="mt-6" size="lg" disabled={creating || verifying || booking?.bookingStatus !== 'PENDING'} onClick={startPayment}>
                {verifying ? 'Verifying payment…' : creating ? 'Creating payment…' : 'Create Payment'}
              </Button>
              <p className="mt-3 text-xs leading-5 text-slate-500">Seat holds are backend-managed and can expire. If the backend reports an expired hold, restart from seat selection rather than forcing the payment flow.</p>
            </>
          )}
        </section>
        <div className="h-fit xl:sticky xl:top-24"><BookingSummary booking={booking} flight={flight} /></div>
      </div>
    </div>
  )
}
