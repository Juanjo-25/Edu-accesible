import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { Download, Eye, FileText, Image, LoaderCircle, Upload, UserRound } from 'lucide-react'
import { docentesApi, materialesApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import useAbrirArchivo from '../../hooks/useAbrirArchivo.js'
import { useAuth } from '../../context/AuthContext.jsx'
import { TIPOS_MATERIAL } from '../../utils/constantes.js'
import { formatBytes, formatFecha } from '../../utils/format.js'
import { TipoBadge } from '../ui/Badges.jsx'
import Alerta from '../ui/Alerta.jsx'
import EstadoVacio from '../ui/EstadoVacio.jsx'
import Spinner from '../ui/Spinner.jsx'
import SubirMaterialModal from './SubirMaterialModal.jsx'
import VisorDocumento from './VisorDocumento.jsx'

const SIN_DOCENTE = 'sin-docente'
const ETIQUETA_SIN_DOCENTE = 'Sin docente asignado'

function Chip({ activo, onClick, children }) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-pressed={activo}
      className={`rounded-full px-3.5 py-1.5 text-sm font-semibold transition ${
        activo ? 'bg-brand-600 text-white' : 'bg-white text-slate-600 ring-1 ring-inset ring-slate-200 hover:bg-slate-50'
      }`}
    >
      {children}
    </button>
  )
}

function TarjetaMaterial({ material: m, mostrarDocente, onVer, onDescargar, descargando }) {
  const IconoArchivo = m.contentType?.startsWith('image/') ? Image : FileText
  return (
    <li className="card group flex flex-col gap-4 p-4 transition hover:border-brand-300 hover:shadow-md sm:flex-row sm:items-center">
      {/* Toda la tarjeta (menos "Descargar") abre el visor dentro de la página */}
      <button
        type="button"
        onClick={onVer}
        aria-label={`Ver documento: ${m.titulo}`}
        title="Ver sin descargar"
        className="flex min-w-0 flex-1 cursor-pointer items-center gap-4 rounded-xl text-left"
      >
        <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-slate-100 text-slate-500 transition group-hover:bg-brand-50 group-hover:text-brand-600">
          <IconoArchivo className="h-6 w-6" aria-hidden="true" />
        </span>
        <span className="min-w-0 flex-1">
          <span className="flex flex-wrap items-center gap-2">
            <TipoBadge tipo={m.tipo} />
            <span className="font-semibold text-slate-900 group-hover:text-brand-700">{m.titulo}</span>
          </span>
          {m.descripcion && <span className="mt-1 block text-sm text-slate-600">{m.descripcion}</span>}
          <span className="mt-1 block text-xs text-slate-500">
            {mostrarDocente && <>Docente: {m.docenteNombre ?? ETIQUETA_SIN_DOCENTE} · </>}
            Aportado por {m.autorNombre} · {formatFecha(m.creadoEn)} · {formatBytes(m.tamanoBytes)}
          </span>
        </span>
        <span className="hidden shrink-0 items-center gap-1 text-sm font-semibold text-brand-600 opacity-0 transition group-hover:opacity-100 sm:inline-flex">
          <Eye className="h-4 w-4" aria-hidden="true" />
          Ver
        </span>
      </button>
      <button type="button" className="btn-secondary shrink-0" disabled={descargando} onClick={onDescargar}>
        {descargando ? (
          <LoaderCircle className="h-4 w-4 animate-spin" aria-hidden="true" />
        ) : (
          <Download className="h-4 w-4" aria-hidden="true" />
        )}
        Descargar
      </button>
    </li>
  )
}

/** Agrupa por docente (orden alfabético) y deja al final los materiales sin docente. */
function agruparPorDocente(materiales) {
  const grupos = new Map()
  materiales.forEach((m) => {
    const clave = m.docenteId ?? SIN_DOCENTE
    if (!grupos.has(clave)) grupos.set(clave, { clave, nombre: m.docenteNombre ?? ETIQUETA_SIN_DOCENTE, items: [] })
    grupos.get(clave).items.push(m)
  })
  return [...grupos.values()].sort((a, b) => {
    if (a.clave === SIN_DOCENTE) return 1
    if (b.clave === SIN_DOCENTE) return -1
    return a.nombre.localeCompare(b.nombre, 'es')
  })
}

export default function MaterialesTab({ materia }) {
  const { autenticado } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [tipo, setTipo] = useState('')
  const [docente, setDocente] = useState('')
  const [modalAbierto, setModalAbierto] = useState(false)
  const [enVisor, setEnVisor] = useState(null)
  const { abrir, abriendoId } = useAbrirArchivo()

  const { datos: docentesMateria } = useConsulta(() => docentesApi.deMateria(materia.id), [materia.id], {
    inicial: { docentes: [], materialesSinDocente: 0 },
  })
  const { datos: materiales, cargando, error, recargar } = useConsulta(
    () =>
      materialesApi.aprobados(materia.id, {
        tipo: tipo || undefined,
        docenteId: docente && docente !== SIN_DOCENTE ? docente : undefined,
        sinDocente: docente === SIN_DOCENTE,
      }),
    [materia.id, tipo, docente],
    { inicial: [] },
  )

  const exigirSesion = (accion) => {
    if (!autenticado) {
      navigate('/login', { state: { from: location } })
      return
    }
    accion()
  }

  const listaDocentes = docentesMateria?.docentes ?? []
  const sinDocente = docentesMateria?.materialesSinDocente ?? 0
  const hayFiltroDocentes = listaDocentes.length > 0 || sinDocente > 0
  const agrupar = docente === '' && hayFiltroDocentes
  const grupos = agrupar ? agruparPorDocente(materiales ?? []) : []

  const renderTarjeta = (m, mostrarDocente) => (
    <TarjetaMaterial
      key={m.id}
      material={m}
      mostrarDocente={mostrarDocente}
      descargando={abriendoId === m.id}
      onVer={() => exigirSesion(() => setEnVisor(m))}
      onDescargar={() => exigirSesion(() => abrir(m.id))}
    />
  )

  return (
    <div>
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div className="space-y-3">
          <div className="flex flex-wrap items-center gap-2" role="group" aria-label="Filtrar por tipo de material">
            <span className="w-16 text-xs font-semibold uppercase tracking-wide text-slate-400">Tipo</span>
            <Chip activo={tipo === ''} onClick={() => setTipo('')}>
              Todos
            </Chip>
            {TIPOS_MATERIAL.map((t) => (
              <Chip key={t.valor} activo={tipo === t.valor} onClick={() => setTipo(t.valor)}>
                {t.etiqueta}
              </Chip>
            ))}
          </div>
          {hayFiltroDocentes && (
            <div className="flex flex-wrap items-center gap-2" role="group" aria-label="Filtrar por docente">
              <span className="w-16 text-xs font-semibold uppercase tracking-wide text-slate-400">Docente</span>
              <Chip activo={docente === ''} onClick={() => setDocente('')}>
                Todos
              </Chip>
              {listaDocentes.map((d) => (
                <Chip key={d.id} activo={docente === String(d.id)} onClick={() => setDocente(String(d.id))}>
                  {d.nombre} <span className="opacity-70">({d.totalMateriales})</span>
                </Chip>
              ))}
              {sinDocente > 0 && (
                <Chip activo={docente === SIN_DOCENTE} onClick={() => setDocente(SIN_DOCENTE)}>
                  Sin docente <span className="opacity-70">({sinDocente})</span>
                </Chip>
              )}
            </div>
          )}
        </div>
        <button type="button" className="btn-primary shrink-0" onClick={() => exigirSesion(() => setModalAbierto(true))}>
          <Upload className="h-4 w-4" aria-hidden="true" />
          Subir aporte
        </button>
      </div>

      <div className="mt-6">
        {cargando && <Spinner texto="Cargando materiales..." />}
        {!cargando && error && (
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
        {!cargando && !error && materiales.length === 0 && (
          <EstadoVacio
            icono={FileText}
            titulo={tipo || docente ? 'No hay materiales con estos filtros' : 'Aún no hay materiales aprobados'}
            descripcion="Sé el primero en compartir un taller, parcial o examen. Un moderador lo revisará antes de publicarlo."
          >
            <button type="button" className="btn-primary" onClick={() => exigirSesion(() => setModalAbierto(true))}>
              <Upload className="h-4 w-4" aria-hidden="true" />
              Subir un aporte
            </button>
          </EstadoVacio>
        )}

        {/* Vista "Todos los docentes": un bloque por docente */}
        {!cargando && !error && materiales.length > 0 && agrupar && (
          <div className="space-y-8">
            {grupos.map((g) => (
              <section key={g.clave} aria-labelledby={`docente-${g.clave}`}>
                <h3 id={`docente-${g.clave}`} className="mb-3 flex items-center gap-2 text-sm font-bold text-slate-700">
                  <span className="flex h-7 w-7 items-center justify-center rounded-full bg-brand-50 text-brand-600">
                    <UserRound className="h-4 w-4" aria-hidden="true" />
                  </span>
                  {g.nombre}
                  <span className="font-normal text-slate-400">
                    · {g.items.length} {g.items.length === 1 ? 'material' : 'materiales'}
                  </span>
                </h3>
                <ul className="grid gap-3">{g.items.map((m) => renderTarjeta(m, false))}</ul>
              </section>
            ))}
          </div>
        )}

        {/* Un docente elegido (o sin docentes todavía): lista simple */}
        {!cargando && !error && materiales.length > 0 && !agrupar && (
          <ul className="grid gap-3">{materiales.map((m) => renderTarjeta(m, true))}</ul>
        )}

        {!autenticado && materiales.length > 0 && (
          <p className="mt-4 text-center text-sm text-slate-500">Inicia sesión para ver y descargar los archivos.</p>
        )}
        {autenticado && materiales.length > 0 && (
          <p className="mt-4 text-center text-xs text-slate-500">
            Pulsa un material para verlo aquí mismo, sin descargarlo.
          </p>
        )}
      </div>

      <SubirMaterialModal abierto={modalAbierto} materia={materia} onCerrar={() => setModalAbierto(false)} />
      <VisorDocumento material={enVisor} onCerrar={() => setEnVisor(null)} />
    </div>
  )
}
