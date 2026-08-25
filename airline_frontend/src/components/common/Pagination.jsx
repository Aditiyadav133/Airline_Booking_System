import Button from './Button'

export default function Pagination({ page = 0, totalPages = 0, onPageChange }) {
  if (totalPages <= 1) return null
  return (
    <div className="mt-6 flex items-center justify-between gap-4">
      <Button variant="secondary" size="sm" disabled={page <= 0} onClick={() => onPageChange(page - 1)}>Previous</Button>
      <span className="text-sm text-slate-600">Page <strong>{page + 1}</strong> of <strong>{totalPages}</strong></span>
      <Button variant="secondary" size="sm" disabled={page >= totalPages - 1} onClick={() => onPageChange(page + 1)}>Next</Button>
    </div>
  )
}
