import { useId, useState } from 'react'
import { Plus, Search, X } from 'lucide-react'
import { catalogoApi } from '../../api/services.js'
import useDebounce from '../../hooks/useDebounce.js'
import useConsulta from '../../hooks/useConsulta.js'

/**
 * Selector múltiple de materias con búsqueda en el catálogo (para postulación y perfil de asesor).
 * seleccionadas: [{ id, codigo, nombre, universidadSigla? }]
 */
export default function SelectorMaterias({ seleccionadas, onCambiar, maximo = 10, error }) {
  const idInput = useId()
  const [texto, setTexto] = useState('')
  const busqueda = useDebounce(texto.trim(), 300)
  const { datos: resultados, cargando } = useConsulta(
    () => catalogoApi.materias({ q: busqueda }),
    [busqueda],
    { habilitada: busqueda.length >= 2, inicial: [] },
  )

  const idsSeleccionados = new Set(seleccionadas.map((m) => m.id))
  const disponibles = (busqueda.length >= 2 ? resultados ?? [] : []).filter((m) => !idsSeleccionados.has(m.id))
  const lleno = seleccionadas.length >= maximo

  const agregar = (materia) => {
    if (lleno) return
    onCambiar([...seleccionadas, materia])
    setTexto('')
  }

  const quitar = (id) => onCambiar(seleccionadas.filter((m) => m.id !== id))

  return (
    <div>
      <label htmlFor={idInput} className="label">
        Materias que dictas <span className="font-normal text-slate-400">({seleccionadas.length}/{maximo})</span>
      </label>

      {seleccionadas.length > 0 && (
        <ul className="mb-2 flex flex-wrap gap-2">
          {seleccionadas.map((m) => (
            <li
              key={m.id}
              className="inline-flex items-center gap-1 rounded-full bg-brand-50 py-1 pl-3 pr-1 text-xs font-medium text-brand-700 ring-1 ring-inset ring-brand-200"
            >
              {m.codigo} · {m.nombre}
              {m.universidadSigla && <span className="text-brand-400">({m.universidadSigla})</span>}
              <button
                type="button"
                onClick={() => quitar(m.id)}
                className="rounded-full p-0.5 hover:bg-brand-100"
                aria-label={`Quitar ${m.nombre}`}
              >
                <X className="h-3.5 w-3.5" aria-hidden="true" />
              </button>
            </li>
          ))}
        </ul>
      )}

      <div className="relative">
        <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" aria-hidden="true" />
        <input
          id={idInput}
          type="search"
          value={texto}
          onChange={(e) => setTexto(e.target.value)}
          disabled={lleno}
          placeholder={lleno ? 'Alcanzaste el máximo de materias' : 'Busca por nombre o código (mín. 2 letras)'}
          className={`input pl-9 ${error ? 'input-error' : ''}`}
          autoComplete="off"
        />
      </div>

      {busqueda.length >= 2 && !lleno && (
        <div className="mt-2 max-h-56 overflow-y-auto rounded-lg border border-slate-200 bg-white">
          {cargando && <p className="px-3 py-2 text-sm text-slate-500">Buscando...</p>}
          {!cargando && disponibles.length === 0 && (
            <p className="px-3 py-2 text-sm text-slate-500">Sin resultados para “{busqueda}”.</p>
          )}
          {!cargando &&
            disponibles.map((m) => (
              <button
                key={m.id}
                type="button"
                onClick={() => agregar(m)}
                className="flex w-full items-center justify-between gap-3 px-3 py-2 text-left text-sm hover:bg-slate-50"
              >
                <span>
                  <span className="font-semibold text-slate-800">{m.codigo}</span> · {m.nombre}
                  <span className="block text-xs text-slate-500">
                    {m.universidadSigla} · {m.facultadNombre}
                  </span>
                </span>
                <Plus className="h-4 w-4 shrink-0 text-brand-600" aria-hidden="true" />
              </button>
            ))}
        </div>
      )}
      {error && <p className="error-campo">{error}</p>}
    </div>
  )
}
