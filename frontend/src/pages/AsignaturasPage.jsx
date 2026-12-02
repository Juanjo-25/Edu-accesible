import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { BookOpen, ChevronRight, Search, SlidersHorizontal } from 'lucide-react'
import { catalogoApi } from '../api/services.js'
import useConsulta from '../hooks/useConsulta.js'
import useDebounce from '../hooks/useDebounce.js'
import Alerta from '../components/ui/Alerta.jsx'
import EstadoVacio from '../components/ui/EstadoVacio.jsx'

function TarjetaMateria({ materia }) {
  return (
    <Link
      to={`/asignaturas/${materia.id}`}
      className="card group flex min-w-0 flex-col p-5 transition hover:-translate-y-0.5 hover:border-brand-300"
    >
      <div className="flex items-center justify-between gap-2">
        <span className="badge bg-slate-100 text-slate-700">{materia.codigo}</span>
        {materia.semestre && <span className="text-xs text-slate-500">Semestre {materia.semestre}</span>}
      </div>
      <h3 className="mt-3 text-lg font-semibold text-slate-900 group-hover:text-brand-700">{materia.nombre}</h3>
      {materia.descripcion && <p className="mt-1 line-clamp-2 text-sm text-slate-500">{materia.descripcion}</p>}
      <div className="mt-4 flex items-center justify-between gap-2 border-t border-slate-100 pt-3 text-xs text-slate-500">
        <span className="truncate">
          <strong className="text-slate-700">{materia.universidadSigla}</strong> · {materia.facultadNombre}
        </span>
        <ChevronRight className="h-4 w-4 shrink-0 text-slate-300 group-hover:text-brand-600" aria-hidden="true" />
      </div>
    </Link>
  )
}

export default function AsignaturasPage() {
  const [params, setParams] = useSearchParams()
  const universidadId = params.get('universidadId') ?? ''
  const facultadId = params.get('facultadId') ?? ''
  const q = params.get('q') ?? ''

  const [texto, setTexto] = useState(q)
  const textoRetrasado = useDebounce(texto.trim(), 350)

  // Los filtros viven en la URL: /asignaturas?universidadId=1&facultadId=2&q=calculo
  const actualizarParams = (cambios) => {
    const siguiente = new URLSearchParams(params)
    Object.entries(cambios).forEach(([clave, valor]) => {
      if (valor) siguiente.set(clave, valor)
      else siguiente.delete(clave)
    })
    setParams(siguiente, { replace: true })
  }

  useEffect(() => {
    if (textoRetrasado !== q) actualizarParams({ q: textoRetrasado })
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [textoRetrasado])

  // Si la URL cambia desde fuera (buscador de la Home, menú), sincroniza el campo de texto.
  useEffect(() => {
    if (q !== textoRetrasado) setTexto(q)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [q])

  const { datos: universidades } = useConsulta(() => catalogoApi.universidades(), [], { inicial: [] })
  const { datos: facultades } = useConsulta(() => catalogoApi.facultades(universidadId), [universidadId], {
    habilitada: Boolean(universidadId),
    inicial: [],
  })
  const {
    datos: materias,
    cargando,
    error,
    recargar,
  } = useConsulta(() => catalogoApi.materias({ universidadId, facultadId, q }), [universidadId, facultadId, q], {
    inicial: [],
  })

  const hayFiltros = Boolean(universidadId || facultadId || q)

  return (
    <section className="contenedor py-10">
      <header>
        <h1 className="text-3xl font-bold text-slate-900">Catálogo de asignaturas</h1>
        <p className="mt-1 text-slate-500">Filtra por universidad y facultad, o busca por nombre o código.</p>
      </header>

      <div className="card mt-6 p-4 sm:p-5">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-700">
          <SlidersHorizontal className="h-4 w-4" aria-hidden="true" />
          Filtros
        </div>
        <div className="mt-3 grid gap-3 md:grid-cols-3">
          <div>
            <label htmlFor="filtro-universidad" className="label">
              Universidad
            </label>
            <select
              id="filtro-universidad"
              className="input"
              value={universidadId}
              onChange={(e) => actualizarParams({ universidadId: e.target.value, facultadId: '' })}
            >
              <option value="">Todas las universidades</option>
              {(universidades ?? []).map((u) => (
                <option key={u.id} value={u.id}>
                  {u.sigla} · {u.nombre}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="filtro-facultad" className="label">
              Facultad / Carrera
            </label>
            <select
              id="filtro-facultad"
              className="input"
              value={facultadId}
              disabled={!universidadId}
              onChange={(e) => actualizarParams({ facultadId: e.target.value })}
            >
              <option value="">{universidadId ? 'Todas las facultades' : 'Primero elige universidad'}</option>
              {(facultades ?? []).map((f) => (
                <option key={f.id} value={f.id}>
                  {f.nombre}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="filtro-texto" className="label">
              Materia
            </label>
            <div className="relative">
              <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" aria-hidden="true" />
              <input
                id="filtro-texto"
                type="search"
                className="input pl-9"
                placeholder="Nombre o código"
                value={texto}
                onChange={(e) => setTexto(e.target.value)}
              />
            </div>
          </div>
        </div>
        {hayFiltros && (
          <button
            type="button"
            className="mt-3 text-sm font-semibold text-brand-600 hover:text-brand-700"
            onClick={() => {
              setTexto('')
              setParams({}, { replace: true })
            }}
          >
            Limpiar filtros
          </button>
        )}
      </div>

      <div className="mt-8">
        {error && (
          <Alerta
            tipo="error"
            accion={
              <button type="button" className="btn-secondary btn-sm" onClick={recargar}>
                Reintentar
              </button>
            }
          >
            {error}
          </Alerta>
        )}

        {!error && cargando && (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3" aria-hidden="true">
            {[1, 2, 3, 4, 5, 6].map((n) => (
              <div key={n} className="card h-40 animate-pulse bg-slate-100" />
            ))}
          </div>
        )}

        {!error && !cargando && materias?.length === 0 && (
          <EstadoVacio
            icono={BookOpen}
            titulo="No encontramos materias"
            descripcion="Prueba con otro nombre o código, o cambia la universidad seleccionada."
          />
        )}

        {!error && !cargando && materias?.length > 0 && (
          <>
            <p className="mb-4 text-sm text-slate-500" aria-live="polite">
              {materias.length} {materias.length === 1 ? 'materia encontrada' : 'materias encontradas'}
            </p>
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {materias.map((m) => (
                <TarjetaMateria key={m.id} materia={m} />
              ))}
            </div>
          </>
        )}
      </div>
    </section>
  )
}
