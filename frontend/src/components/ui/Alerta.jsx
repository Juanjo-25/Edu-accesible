import { CircleAlert, CircleCheck, Info, TriangleAlert } from 'lucide-react'

const ESTILOS = {
  error: { clase: 'border-rose-200 bg-rose-50 text-rose-800', Icono: CircleAlert },
  exito: { clase: 'border-emerald-200 bg-emerald-50 text-emerald-800', Icono: CircleCheck },
  aviso: { clase: 'border-amber-200 bg-amber-50 text-amber-800', Icono: TriangleAlert },
  info: { clase: 'border-sky-200 bg-sky-50 text-sky-800', Icono: Info },
}

export default function Alerta({ tipo = 'info', titulo, children, accion, className = '' }) {
  const { clase, Icono } = ESTILOS[tipo] ?? ESTILOS.info
  return (
    <div
      role={tipo === 'error' ? 'alert' : 'status'}
      className={`flex items-start gap-3 rounded-xl border px-4 py-3 text-sm ${clase} ${className}`}
    >
      <Icono className="mt-0.5 h-5 w-5 shrink-0" aria-hidden="true" />
      <div className="flex-1">
        {titulo && <p className="font-semibold">{titulo}</p>}
        {children && <div className={titulo ? 'mt-0.5' : ''}>{children}</div>}
      </div>
      {accion}
    </div>
  )
}
