export default function LoadingState({ label = 'Loading…', fullPage = false }) {
  return (
    <div className={`${fullPage ? 'min-h-[55vh]' : 'min-h-32'} flex items-center justify-center`}>
      <div className="flex items-center gap-3 text-sm font-medium text-slate-600">
        <span className="h-5 w-5 animate-spin rounded-full border-2 border-slate-200 border-t-brand-600" />
        {label}
      </div>
    </div>
  )
}
