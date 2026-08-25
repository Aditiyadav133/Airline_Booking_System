import SeatLegend from './SeatLegend'

function parseSeatNumber(seatNumber) {
  const match = String(seatNumber || '').match(/^(\d+)([A-Za-z]+)$/)
  if (!match) return { row: Number.MAX_SAFE_INTEGER, column: seatNumber || '', raw: seatNumber || '' }
  return { row: Number(match[1]), column: match[2].toUpperCase(), raw: seatNumber }
}

function seatClasses(status, selected) {
  if (selected) return 'border-brand-700 bg-brand-600 text-white shadow-sm ring-2 ring-brand-200'
  if (status === 'AVAILABLE') return 'border-emerald-300 bg-emerald-50 text-emerald-800 hover:border-emerald-500 hover:bg-emerald-100'
  if (status === 'RESERVED') return 'cursor-not-allowed border-amber-300 bg-amber-100 text-amber-700'
  if (status === 'BOOKED') return 'cursor-not-allowed border-slate-300 bg-slate-200 text-slate-500'
  if (status === 'CANCELLED') return 'cursor-not-allowed border-red-200 bg-red-50 text-red-500'
  return 'cursor-not-allowed border-slate-200 bg-slate-100 text-slate-400'
}

export default function SeatMatrix({ seats, selectedSeatIds, onToggle }) {
  const sorted = [...seats].sort((a, b) => {
    const pa = parseSeatNumber(a.seatNumber)
    const pb = parseSeatNumber(b.seatNumber)
    return pa.row - pb.row || pa.column.localeCompare(pb.column)
  })

  const rows = sorted.reduce((acc, seat) => {
    const parsed = parseSeatNumber(seat.seatNumber)
    const key = Number.isFinite(parsed.row) ? parsed.row : parsed.raw
    acc[key] = acc[key] || []
    acc[key].push({ ...seat, parsed })
    return acc
  }, {})

  const rowEntries = Object.entries(rows).sort(([a], [b]) => Number(a) - Number(b))

  return (
    <div className="surface overflow-hidden">
      <div className="border-b border-slate-200 px-5 py-4">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h2 className="font-semibold text-ink">Choose your seats</h2>
            <p className="mt-1 text-xs text-slate-500">Seat state is loaded from the backend. Selection itself is not a hold.</p>
          </div>
          <SeatLegend />
        </div>
      </div>

      <div className="overflow-x-auto p-5">
        <div className="mx-auto min-w-[480px] max-w-xl rounded-[2rem] border border-slate-200 bg-slate-50 p-5">
          <div className="mb-6 rounded-t-[2rem] border border-slate-200 bg-white py-3 text-center text-xs font-semibold uppercase tracking-[0.2em] text-slate-400">
            Front of aircraft
          </div>

          <div className="space-y-2.5">
            {rowEntries.map(([row, rowSeats]) => {
              const byColumn = Object.fromEntries(rowSeats.map((seat) => [seat.parsed.column, seat]))
              const columns = ['A', 'B', 'C', 'D', 'E', 'F']
              return (
                <div key={row} className="grid grid-cols-[28px_repeat(3,48px)_28px_repeat(3,48px)] items-center justify-center gap-2">
                  <span className="text-center text-xs font-semibold text-slate-400">{row}</span>
                  {columns.slice(0, 3).map((column) => {
                    const seat = byColumn[column]
                    if (!seat) return <span key={column} className="h-11 w-12" />
                    const selected = selectedSeatIds.includes(seat.seatId)
                    const selectable = seat.status === 'AVAILABLE'
                    return (
                      <button
                        key={seat.seatId}
                        type="button"
                        disabled={!selectable}
                        onClick={() => selectable && onToggle(seat)}
                        title={`${seat.seatNumber} — ${selected ? 'SELECTED' : seat.status}`}
                        aria-pressed={selected}
                        className={`h-11 w-12 rounded-lg border text-xs font-bold transition ${seatClasses(seat.status, selected)}`}
                      >
                        {seat.seatNumber}
                      </button>
                    )
                  })}
                  <span className="text-center text-[10px] font-semibold uppercase tracking-widest text-slate-300">aisle</span>
                  {columns.slice(3).map((column) => {
                    const seat = byColumn[column]
                    if (!seat) return <span key={column} className="h-11 w-12" />
                    const selected = selectedSeatIds.includes(seat.seatId)
                    const selectable = seat.status === 'AVAILABLE'
                    return (
                      <button
                        key={seat.seatId}
                        type="button"
                        disabled={!selectable}
                        onClick={() => selectable && onToggle(seat)}
                        title={`${seat.seatNumber} — ${selected ? 'SELECTED' : seat.status}`}
                        aria-pressed={selected}
                        className={`h-11 w-12 rounded-lg border text-xs font-bold transition ${seatClasses(seat.status, selected)}`}
                      >
                        {seat.seatNumber}
                      </button>
                    )
                  })}
                </div>
              )
            })}
          </div>
        </div>
      </div>
    </div>
  )
}
