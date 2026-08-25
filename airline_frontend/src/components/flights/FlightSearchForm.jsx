import { useEffect, useMemo, useState } from 'react'
import { airportApi } from '../../api/airportApi'
import { isAuthError } from '../../utils/errors'
import Alert from '../common/Alert'
import Button from '../common/Button'
import FormField from '../common/FormField'

function normalizeCode(value) {
  return value.trim().toUpperCase().slice(0, 3)
}

export default function FlightSearchForm({ initialValues, onSearch, searching = false, compact = false }) {
  const [values, setValues] = useState({
    sourceAirportCode: initialValues?.sourceAirportCode || '',
    destinationAirportCode: initialValues?.destinationAirportCode || '',
    departureDate: initialValues?.departureDate || '',
  })
  const [errors, setErrors] = useState({})
  const [airports, setAirports] = useState([])
  const [airportNotice, setAirportNotice] = useState('')

  useEffect(() => {
    let active = true
    airportApi.list()
      .then((response) => {
        if (active) setAirports(response.data || [])
      })
      .catch((error) => {
        if (!active) return
        if (isAuthError(error)) {
          setAirportNotice('Airport suggestions require authentication on the current backend. You can still enter a valid 3-letter IATA code manually.')
        } else {
          setAirportNotice('Airport suggestions are currently unavailable. Enter 3-letter IATA codes manually.')
        }
      })
    return () => { active = false }
  }, [])

  useEffect(() => {
    if (!initialValues) return
    setValues({
      sourceAirportCode: initialValues.sourceAirportCode || '',
      destinationAirportCode: initialValues.destinationAirportCode || '',
      departureDate: initialValues.departureDate || '',
    })
  }, [initialValues])

  const today = useMemo(() => {
    const now = new Date()
    const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000)
    return local.toISOString().slice(0, 10)
  }, [])

  const validate = () => {
    const next = {}
    const codePattern = /^[A-Z]{3}$/
    if (!codePattern.test(values.sourceAirportCode)) next.sourceAirportCode = 'Enter a valid 3-letter IATA code.'
    if (!codePattern.test(values.destinationAirportCode)) next.destinationAirportCode = 'Enter a valid 3-letter IATA code.'
    if (values.sourceAirportCode && values.destinationAirportCode && values.sourceAirportCode === values.destinationAirportCode) {
      next.destinationAirportCode = 'Source and destination must be different.'
    }
    if (!values.departureDate) next.departureDate = 'Departure date is required.'
    else if (values.departureDate < today) next.departureDate = 'Departure date cannot be in the past.'
    setErrors(next)
    return Object.keys(next).length === 0
  }

  const submit = (event) => {
    event.preventDefault()
    if (!validate()) return
    onSearch(values)
  }

  const setCode = (key, value) => {
    setValues((current) => ({ ...current, [key]: normalizeCode(value) }))
    setErrors((current) => ({ ...current, [key]: undefined }))
  }

  return (
    <form onSubmit={submit} className={compact ? '' : 'surface p-4 sm:p-5'}>
      <div className="grid gap-4 md:grid-cols-[1fr_1fr_1fr_auto] md:items-end">
        <FormField label="From" error={errors.sourceAirportCode}>
          <input
            className="field uppercase"
            list="airport-codes"
            value={values.sourceAirportCode}
            onChange={(e) => setCode('sourceAirportCode', e.target.value)}
            placeholder="DEL"
            autoComplete="off"
          />
        </FormField>
        <FormField label="To" error={errors.destinationAirportCode}>
          <input
            className="field uppercase"
            list="airport-codes"
            value={values.destinationAirportCode}
            onChange={(e) => setCode('destinationAirportCode', e.target.value)}
            placeholder="BOM"
            autoComplete="off"
          />
        </FormField>
        <FormField label="Departure" error={errors.departureDate}>
          <input
            type="date"
            min={today}
            className="field"
            value={values.departureDate}
            onChange={(e) => {
              setValues((current) => ({ ...current, departureDate: e.target.value }))
              setErrors((current) => ({ ...current, departureDate: undefined }))
            }}
          />
        </FormField>
        <Button type="submit" size="lg" disabled={searching} className="w-full md:w-auto">
          {searching ? 'Searching…' : 'Search Flights'}
        </Button>
      </div>

      <datalist id="airport-codes">
        {airports.map((airport) => (
          <option key={`${airport.iataCode}-${airport.airportName}`} value={airport.iataCode}>
            {airport.airportName} — {airport.city}
          </option>
        ))}
      </datalist>

      {airportNotice && <Alert type="warning" className="mt-4">{airportNotice}</Alert>}
    </form>
  )
}
