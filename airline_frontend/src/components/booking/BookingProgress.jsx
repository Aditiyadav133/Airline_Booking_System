const steps = ['Search', 'Flight', 'Seats', 'Passengers', 'Payment', 'Confirmation']

export default function BookingProgress({ current }) {
  const currentIndex = steps.indexOf(current)
  return (
    <div className="mb-6 overflow-x-auto rounded-xl border border-slate-200 bg-white px-3 py-3">
      <div className="flex min-w-[620px] items-center">
        {steps.map((step, index) => (
          <div key={step} className="flex flex-1 items-center last:flex-none">
            <div className="flex items-center gap-2">
              <span className={`grid h-7 w-7 place-items-center rounded-full text-xs font-bold ${index <= currentIndex ? 'bg-brand-600 text-white' : 'bg-slate-100 text-slate-400'}`}>{index + 1}</span>
              <span className={`text-xs font-semibold ${index <= currentIndex ? 'text-ink' : 'text-slate-400'}`}>{step}</span>
            </div>
            {index < steps.length - 1 && <span className={`mx-3 h-px flex-1 ${index < currentIndex ? 'bg-brand-300' : 'bg-slate-200'}`} />}
          </div>
        ))}
      </div>
    </div>
  )
}
