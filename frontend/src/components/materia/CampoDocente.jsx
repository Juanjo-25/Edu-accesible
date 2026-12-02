import { useId, useState } from 'react'
import { CircleCheck, Search, UserPlus } from 'lucide-react'
import { docentesApi } from '../../api/services.js'
import useDebounce from '../../hooks/useDebounce.js'
import useConsulta from '../../hooks/useConsulta.js'

/** Igual que el backend: minúsculas, sin tildes y con un solo espacio entre palabras. */
function normalizar(texto) {
  return texto.trim().replace(/\s+/g, ' ').toLowerCase().normalize('NFD').replace(/\p{M}/gu, '')
}

/**
 * Campo obligatorio "Docente" con autocompletado.
 * valor = { id, nombre }: id es null mientras el estudiante escribe un docente que aún no existe.
 */
export default function CampoDocente({ universidadId, valor, onCambiar, error }) {
  const idInput = useId()
  const idAyuda = useId()
  const [enfocado, setEnfocado] = useState(false)
  const texto = valor.nombre
  const busqueda = useDebounce(texto.trim(), 250)
  const { datos: resultados, cargando } = useConsulta(
    () => docentesApi.buscar(universidadId, busqueda),
    [universidadId, busqueda],
    { habilitada: Boolean(universidadId) && busqueda.length >= 2 && !valor.id, inicial: [] },
  )

  const coincidenciaExacta = (resultados ?? []).find((d) => normalizar(d.nombre) === normalizar(texto))
  const mostrarLista = enfocado && !valor.id && busqueda.length >= 2
  const esNuevo = !valor.id && texto.trim().length >= 3 && !coincidenciaExacta && !cargando

  const elegir = (docente) => {
    onCambiar({ id: docente.id, nombre: docente.nombre })
    setEnfocado(false)
  }

  return (
    <div className="relative">
      <label htmlFor={idInput} className="label">
        Docente
      </label>
      <div className="relative">
        <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" aria-hidden="true" />
        <input
          id={idInput}
          type="text"
          autoComplete="off"
          value={texto}
          maxLength={150}
          placeholder="Busca o escribe el nombre del docente"
          className={`input pl-9 ${error ? 'input-error' : ''}`}
          aria-describedby={idAyuda}
          aria-invalid={Boolean(error)}
          onChange={(e) => onCambiar({ id: null, nombre: e.target.value })}
          onFocus={() => setEnfocado(true)}
          onBlur={() => window.setTimeout(() => setEnfocado(false), 150)}
        />
      </div>

      {mostrarLista && (
        <div className="absolute z-10 mt-1 max-h-52 w-full overflow-y-auto rounded-lg border border-slate-200 bg-white shadow-lg">
          {cargando && <p className="px-3 py-2 text-sm text-slate-500">Buscando docentes...</p>}
          {!cargando &&
            (resultados ?? []).map((d) => (
              <button
                key={d.id}
                type="button"
                onMouseDown={(e) => e.preventDefault()}
                onClick={() => elegir(d)}
                className="flex w-full items-center gap-2 px-3 py-2 text-left text-sm hover:bg-slate-50"
              >
                <CircleCheck className="h-4 w-4 text-slate-300" aria-hidden="true" />
                {d.nombre}
              </button>
            ))}
          {!cargando && (resultados ?? []).length === 0 && (
            <p className="px-3 py-2 text-sm text-slate-500">Aún no hay docentes con ese nombre.</p>
          )}
        </div>
      )}

      <div id={idAyuda}>
        {error && <p className="error-campo">{error}</p>}
        {!error && valor.id && (
          <p className="mt-1 flex items-center gap-1 text-xs font-medium text-emerald-700">
            <CircleCheck className="h-3.5 w-3.5" aria-hidden="true" />
            Docente seleccionado
          </p>
        )}
        {!error && esNuevo && (
          <p className="mt-1 flex items-center gap-1 text-xs text-slate-600">
            <UserPlus className="h-3.5 w-3.5" aria-hidden="true" />
            Se agregará <strong className="mx-1">“{texto.trim()}”</strong> como docente nuevo.
          </p>
        )}
        {!error && !valor.id && !esNuevo && (
          <p className="ayuda">Escribe al menos 2 letras para ver los docentes registrados.</p>
        )}
      </div>
    </div>
  )
}
