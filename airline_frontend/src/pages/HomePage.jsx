import { useNavigate } from 'react-router-dom'
import FlightSearchForm from '../components/flights/FlightSearchForm'
import Button from '../components/common/Button'
import { useAuth } from '../context/AuthContext'

export default function HomePage() {
  const navigate = useNavigate()
  const { isAuthenticated } = useAuth()

  const search = (criteria) => {
    const params = new URLSearchParams({
      from: criteria.sourceAirportCode,
      to: criteria.destinationAirportCode,
      date: criteria.departureDate,
    })
    navigate(`/flights?${params.toString()}`)
  }

  return (
    <>
      <section className="relative overflow-hidden border-b border-slate-200 bg-white">
        <div className="absolute inset-x-0 top-0 h-1 bg-gradient-to-r from-brand-700 via-brand-400 to-coral" />
        <div className="page-wrap py-14 md:py-20">
          <div className="grid items-center gap-10 lg:grid-cols-[1.1fr_.9fr]">
            <div>
              <p className="mb-4 inline-flex rounded-full bg-brand-50 px-3 py-1.5 text-xs font-bold uppercase tracking-[0.16em] text-brand-700">Simple flight booking</p>
              <h1 className="max-w-3xl text-4xl font-bold tracking-[-0.035em] text-ink sm:text-5xl lg:text-6xl">
                Search, choose your seat, and book with clarity.
              </h1>
              <p className="mt-5 max-w-2xl text-base leading-7 text-slate-600 md:text-lg">
                A focused airline booking experience built around live backend flight, seat, booking and payment state—without decorative clutter.
              </p>
              <div className="mt-7 flex flex-wrap gap-3">
                <Button size="lg" onClick={() => navigate('/flights')}>Search flights</Button>
                {!isAuthenticated && <Button size="lg" variant="secondary" onClick={() => navigate('/register')}>Create account</Button>}
              </div>
            </div>

            <div className="surface overflow-hidden p-6">
              <div className="rounded-2xl bg-slate-950 p-6 text-white">
                <div className="flex items-center justify-between text-xs uppercase tracking-[0.18em] text-slate-400">
                  <span>Travel card</span><span>Live backend</span>
                </div>
                <div className="mt-8 grid grid-cols-[1fr_auto_1fr] items-center gap-4">
                  <div><p className="text-2xl font-bold">FROM</p><p className="mt-1 text-xs text-slate-400">Choose airport</p></div>
                  <div className="text-center"><div className="h-px w-20 bg-brand-300" /><span className="mt-2 block text-xs text-brand-200">Flight</span></div>
                  <div className="text-right"><p className="text-2xl font-bold">TO</p><p className="mt-1 text-xs text-slate-400">Choose airport</p></div>
                </div>
                <div className="mt-8 grid grid-cols-3 gap-2">
                  <div className="rounded-xl bg-white/10 p-3"><p className="text-xs text-slate-400">Seats</p><p className="mt-1 font-semibold">Live state</p></div>
                  <div className="rounded-xl bg-white/10 p-3"><p className="text-xs text-slate-400">Booking</p><p className="mt-1 font-semibold">Protected</p></div>
                  <div className="rounded-xl bg-white/10 p-3"><p className="text-xs text-slate-400">Payment</p><p className="mt-1 font-semibold">Verified</p></div>
                </div>
              </div>
            </div>
          </div>

          <div className="mt-10">
            <FlightSearchForm onSearch={search} />
          </div>
        </div>
      </section>

      <section className="page-wrap py-14">
        <div className="grid gap-4 md:grid-cols-3">
          {[
            ['01', 'Search actual flights', 'Search routes, compare fares and departure times, and choose the flight that fits your journey.'],
            ['02', 'Choose real seat state', 'View the aircraft seat layout, check availability, and select the seats you want before booking.'],
            ['03', 'Verify before confirmation', 'Add passenger details, complete secure payment, and keep all your booking information in one place.'],
          ].map(([number, title, copy]) => (
            <article key={number} className="rounded-2xl border border-slate-200 bg-white p-6">
              <span className="text-sm font-bold text-coral">{number}</span>
              <h2 className="mt-4 text-lg font-semibold text-ink">{title}</h2>
              <p className="mt-2 text-sm leading-6 text-slate-600">{copy}</p>
            </article>
          ))}
        </div>
      </section>
    </>
  )
}
