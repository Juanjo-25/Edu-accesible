import { useState } from 'react'
import { Star } from 'lucide-react'
import { ETIQUETA_ESTRELLAS } from '../../utils/constantes.js'
import { formatPromedio } from '../../utils/format.js'

const CINCO = [1, 2, 3, 4, 5]

/** Estrellas de solo lectura con relleno parcial (4,5 pinta cuatro estrellas y media). */
export function EstrellasLectura({ valor, tamano = 'h-4 w-4' }) {
  const porcentaje = valor ? Math.min(100, Math.max(0, (Number(valor) / 5) * 100)) : 0
  const etiqueta = valor ? `${formatPromedio(valor)} de 5 estrellas` : 'Sin calificaciones'
  return (
    <span className="relative inline-flex shrink-0" role="img" aria-label={etiqueta}>
      <span className="flex text-slate-200" aria-hidden="true">
        {CINCO.map((n) => (
          <Star key={n} className={`${tamano} shrink-0 fill-current`} />
        ))}
      </span>
      <span
        className="absolute inset-y-0 left-0 flex overflow-hidden text-amber-400"
        style={{ width: `${porcentaje}%` }}
        aria-hidden="true"
      >
        {CINCO.map((n) => (
          <Star key={n} className={`${tamano} shrink-0 fill-current`} />
        ))}
      </span>
    </span>
  )
}

/**
 * Selector de 1 a 5 estrellas hecho con radios nativos: funciona con flechas del teclado y lectores de pantalla.
 */
export function SelectorEstrellas({ valor, onCambiar, nombre = 'puntuacion', leyenda = 'Tu calificación', error, deshabilitado }) {
  const [resaltada, setResaltada] = useState(0)
  const mostrada = resaltada || valor || 0
  return (
    <fieldset disabled={deshabilitado}>
      <legend className="label">{leyenda}</legend>
      <div className="flex flex-wrap items-center gap-3">
        <div className="flex" onMouseLeave={() => setResaltada(0)}>
          {CINCO.map((n) => (
            <label
              key={n}
              className="cursor-pointer rounded-md p-0.5 has-[:focus-visible]:ring-2 has-[:focus-visible]:ring-brand-500"
              onMouseEnter={() => setResaltada(n)}
            >
              <input
                type="radio"
                name={nombre}
                value={n}
                checked={valor === n}
                onChange={() => onCambiar(n)}
                className="sr-only"
              />
              <Star
                className={`h-8 w-8 transition-colors ${n <= mostrada ? 'fill-amber-400 text-amber-400' : 'text-slate-300'}`}
                aria-hidden="true"
              />
              <span className="sr-only">
                {n} {n === 1 ? 'estrella' : 'estrellas'}: {ETIQUETA_ESTRELLAS[n]}
              </span>
            </label>
          ))}
        </div>
        <span className="text-sm font-medium text-slate-600" aria-hidden="true">
          {mostrada ? ETIQUETA_ESTRELLAS[mostrada] : 'Elige de 1 a 5 estrellas'}
        </span>
      </div>
      {error && <p className="error-campo">{error}</p>}
    </fieldset>
  )
}
