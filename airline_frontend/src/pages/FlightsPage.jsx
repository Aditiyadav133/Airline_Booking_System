import { useEffect, useMemo, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { flightApi } from '../api/flightApi'
import Alert from '../components/common/Alert'
import Button from '../components/common/Button'
import EmptyState from '../components/common/EmptyState'
import LoadingState from '../components/common/LoadingState'
import PageHeader from '../components/common/PageHeader'
import FlightCard from '../components/flights/FlightCard'
import FlightFilters from '../components/flights/FlightFilters'
import FlightSearchForm from '../components/flights/FlightSearchForm'
import { getApiErrorMessage, isAuthError } from '../utils/errors'

export default function FlightsPage() {
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const [flights, setFlights] = useState([])
  const [searching, setSearching] = useState(false)
  const [searched, setSearched] = useState(false)
  const [error, setError] = useState('')
  const [authBlocked, setAuthBlocked] = useState(false)
  const [sort, setSort] = useState('price-asc')
  const [filters, setFilters] = useState({ airline: '', minPrice: '', maxPrice: '', departureBand: '' })

  const criteria = useMemo(() => ({
    sourceAirportCode: searchParams.get('from') || '',
    destinationAirportCode: searchParams.get('to') || '',
    departureDate: searchParams.get('date') || '',
  }), [searchParams])

  const executeSearch = async (nextCriteria) => {
    setSearching(true)
    setSearched(true)
    setError('')
    setAuthBlocked(false)
    try {
      const response = await flightApi.search(nextCriteria)
      setFlights(response.data || [])
    } catch (err) {
      setFlights([])
      if (isAuthError(err)) setAuthBlocked(true)
      setError(getApiErrorMessage(err, 'Unable to search flights.'))
    } finally {
      setSearching(false)
    }
  }

  const submitSearch = (nextCriteria) => {
    setSearchParams({ from: nextCriteria.sourceAirportCode, to: nextCriteria.destinationAirportCode, date: nextCriteria.departureDate })
  }

  useEffect(() => {
    if (criteria.sourceAirportCode && criteria.destinationAirportCode && criteria.departureDate) {
      executeSearch(criteria)
    }
  }, [criteria.sourceAirportCode, criteria.destinationAirportCode, criteria.departureDate])

  const airlines = useMemo(() => [...new Set(flights.map((flight) => flight.airlineName).filter(Boolean))].sort(), [flights])

  const visibleFlights = useMemo(() => {
    const result = flights.filter((flight) => {
      if (filters.airline && flight.airlineName !== filters.airline) return false
      if (filters.minPrice && Number(flight.basePrice) < Number(filters.minPrice)) return false
      if (filters.maxPrice && Number(flight.basePrice) > Number(filters.maxPrice)) return false
      if (filters.departureBand) {
        const hour = new Date(flight.departureTime).getHours()
        if (filters.departureBand === 'morning' && hour >= 12) return false
        if (filters.departureBand === 'afternoon' && (hour < 12 || hour >= 18)) return false
        if (filters.departureBand === 'evening' && hour < 18) return false
      }
      return true
    })

    return result.sort((a, b) => {
      if (sort === 'price-desc') return Number(b.basePrice) - Number(a.basePrice)
      if (sort === 'departure') return new Date(a.departureTime) - new Date(b.departureTime)
      if (sort === 'airline') return String(a.airlineName).localeCompare(String(b.airlineName))
      return Number(a.basePrice) - Number(b.basePrice)
    })
  }, [flights, filters, sort])

  return (
    <div className="page-wrap py-8 md:py-10">
      <PageHeader eyebrow="Flights" title="Find your next flight" description="Search and compare flights to find the best option for your journey." />
      <FlightSearchForm initialValues={criteria} onSearch={submitSearch} searching={searching} />

      {error && (
        <Alert type={authBlocked ? 'warning' : 'error'} className="mt-5" title={authBlocked ? 'Backend authentication required' : 'Search failed'}>
          <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <span>{error}{authBlocked ? ' The UI remains public, but it will not fabricate results when the backend rejects an anonymous request.' : ''}</span>
            {authBlocked && <Button size="sm" onClick={() => navigate('/login', { state: { from: `/flights?${searchParams.toString()}` } })}>Login</Button>}
          </div>
        </Alert>
      )}

      {searching ? <LoadingState label="Searching available flights…" /> : searched && !error ? (
        <div className="mt-7 grid gap-5 lg:grid-cols-[250px_minmax(0,1fr)]">
          <aside>
            <FlightFilters airlines={airlines} values={filters} onChange={setFilters} onClear={() => setFilters({ airline: '', minPrice: '', maxPrice: '', departureBand: '' })} resultCount={visibleFlights.length} />
          </aside>
          <section className="min-w-0">
            <div className="mb-4 flex flex-col gap-3 rounded-xl border border-slate-200 bg-white px-4 py-3 sm:flex-row sm:items-center sm:justify-between">
              <p className="text-sm text-slate-600"><strong className="text-ink">{visibleFlights.length}</strong> result{visibleFlights.length === 1 ? '' : 's'}</p>
              <label className="flex items-center gap-2 text-sm text-slate-600">
                Sort by
                <select className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-medium text-slate-700" value={sort} onChange={(e) => setSort(e.target.value)}>
                  <option value="price-asc">Price: Low → High</option>
                  <option value="price-desc">Price: High → Low</option>
                  <option value="departure">Departure: Earliest</option>
                  <option value="airline">Airline</option>
                </select>
              </label>
            </div>
            {visibleFlights.length ? (
              <div className="space-y-4">
                {visibleFlights.map((flight) => <FlightCard key={flight.flightId} flight={flight} onSelect={(selected) => navigate(`/flights/${selected.flightId}/seats`, { state: { flight: selected } })} />)}
              </div>
            ) : <EmptyState title="No flights match" description="Try clearing filters or search a different date or route." />}
          </section>
        </div>
      ) : !searched ? (
        <div className="mt-7"><EmptyState title="Ready when you are" description="Enter source, destination and departure date to search the flights." /></div>
      ) : null}
    </div>
  )
}
