import { Inbox } from 'lucide-react'

export default function EstadoVacio({ icono: Icono = Inbox, titulo, descripcion, children }) {
  return (
    <div className="flex flex-col items-center justify-center rounded-2xl border border-dashed border-slate-300 bg-white px-6 py-12 text-center">
      <span className="flex h-12 w-12 items-center justify-center rounded-full bg-slate-100">
        <Icono className="h-6 w-6 text-slate-500" aria-hidden="true" />
      </span>
      <h3 className="mt-4 text-base font-semibold text-slate-900">{titulo}</h3>
      {descripcion && <p className="mt-1 max-w-md text-sm text-slate-500">{descripcion}</p>}
      {children && <div className="mt-5">{children}</div>}
    </div>
  )
}
