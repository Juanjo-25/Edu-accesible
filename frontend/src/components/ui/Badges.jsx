import { CircleCheck, CircleX, Clock } from 'lucide-react'
import { ESTILO_ROL, ETIQUETA_ROL } from '../../utils/roles.js'
import { ETIQUETA_TIPO } from '../../utils/constantes.js'

const ESTADOS = {
  PENDIENTE: { etiqueta: 'Pendiente', clase: 'bg-amber-100 text-amber-800', Icono: Clock },
  APROBADO: { etiqueta: 'Aprobado', clase: 'bg-emerald-100 text-emerald-700', Icono: CircleCheck },
  APROBADA: { etiqueta: 'Aprobada', clase: 'bg-emerald-100 text-emerald-700', Icono: CircleCheck },
  RECHAZADO: { etiqueta: 'Rechazado', clase: 'bg-rose-100 text-rose-700', Icono: CircleX },
  RECHAZADA: { etiqueta: 'Rechazada', clase: 'bg-rose-100 text-rose-700', Icono: CircleX },
}

export function EstadoBadge({ estado }) {
  const config = ESTADOS[estado] ?? { etiqueta: estado, clase: 'bg-slate-100 text-slate-700', Icono: Clock }
  const { etiqueta, clase, Icono } = config
  return (
    <span className={`badge ${clase}`}>
      <Icono className="h-3.5 w-3.5" aria-hidden="true" />
      {etiqueta}
    </span>
  )
}

export function RolBadge({ rol }) {
  return <span className={`badge ${ESTILO_ROL[rol] ?? 'bg-slate-100 text-slate-700'}`}>{ETIQUETA_ROL[rol] ?? rol}</span>
}

const ESTILO_TIPO = {
  TALLERES: 'bg-sky-50 text-sky-700 ring-sky-200',
  PARCIALES: 'bg-violet-50 text-violet-700 ring-violet-200',
  EXAMENES: 'bg-rose-50 text-rose-700 ring-rose-200',
  LIBROS: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
  FORMULAS: 'bg-amber-50 text-amber-800 ring-amber-200',
}

export function TipoBadge({ tipo }) {
  return (
    <span className={`badge ring-1 ring-inset ${ESTILO_TIPO[tipo] ?? 'bg-slate-50 text-slate-700 ring-slate-200'}`}>
      {ETIQUETA_TIPO[tipo] ?? tipo}
    </span>
  )
}
