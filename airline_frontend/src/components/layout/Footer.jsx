export default function Footer() {
  return (
    <footer className="mt-16 border-t border-slate-200 bg-white">
      <div className="page-wrap flex flex-col gap-3 py-8 text-sm text-slate-500 sm:flex-row sm:items-center sm:justify-between">
        <p>© {new Date().getFullYear()} AeroBook. Airline booking interface.</p>
        <p>Aims to provide better service.</p>
      </div>
    </footer>
  )
}
