import { LoaderCircle } from 'lucide-react'

export default function Spinner({ texto = 'Cargando...', className = '' }) {
  return (
    <div role="status" className={`flex items-center justify-center gap-3 py-10 text-slate-500 ${className}`}>
      <LoaderCircle className="h-6 w-6 animate-spin text-brand-600" aria-hidden="true" />
      <span className="text-sm font-medium">{texto}</span>
    </div>
  )
}
