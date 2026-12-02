import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { Download, FileText, Image, LoaderCircle, Upload } from 'lucide-react'
import { materialesApi } from '../../api/services.js'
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

export default function MaterialesTab({ materia }) {
  const { autenticado } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [tipo, setTipo] = useState('')
  const [modalAbierto, setModalAbierto] = useState(false)
  const { abrir, abriendoId } = useAbrirArchivo()
  const { datos: materiales, cargando, error, recargar } = useConsulta(
    () => materialesApi.aprobados(materia.id, tipo || undefined),
    [materia.id, tipo],
    { inicial: [] },
  )

  const exigirSesion = (accion) => {
    if (!autenticado) {
      navigate('/login', { state: { from: location } })
      return
    }
    accion()
  }

  const filtros = [{ valor: '', etiqueta: 'Todos' }, ...TIPOS_MATERIAL]

  return (
    <div>
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex flex-wrap gap-2" role="group" aria-label="Filtrar por tipo de material">
          {filtros.map((f) => (
            <button
              key={f.valor || 'todos'}
              type="button"
              onClick={() => setTipo(f.valor)}
              aria-pressed={tipo === f.valor}
              className={`rounded-full px-3.5 py-1.5 text-sm font-semibold transition ${
                tipo === f.valor
                  ? 'bg-brand-600 text-white'
                  : 'bg-white text-slate-600 ring-1 ring-inset ring-slate-200 hover:bg-slate-50'
              }`}
            >
              {f.etiqueta}
            </button>
          ))}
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
            titulo={tipo ? 'No hay materiales de este tipo todavía' : 'Aún no hay materiales aprobados'}
            descripcion="Sé el primero en compartir un taller, parcial o examen. Un moderador lo revisará antes de publicarlo."
          >
            <button type="button" className="btn-primary" onClick={() => exigirSesion(() => setModalAbierto(true))}>
              <Upload className="h-4 w-4" aria-hidden="true" />
              Subir el primer aporte
            </button>
          </EstadoVacio>
        )}
        {!cargando && !error && materiales.length > 0 && (
          <ul className="grid gap-3">
            {materiales.map((m) => {
              const esImagen = m.contentType?.startsWith('image/')
              const IconoArchivo = esImagen ? Image : FileText
              return (
                <li key={m.id} className="card flex flex-col gap-4 p-4 sm:flex-row sm:items-center">
                  <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-slate-100 text-slate-500">
                    <IconoArchivo className="h-6 w-6" aria-hidden="true" />
                  </span>
                  <div className="min-w-0 flex-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <TipoBadge tipo={m.tipo} />
                      <h3 className="font-semibold text-slate-900">{m.titulo}</h3>
                    </div>
                    {m.descripcion && <p className="mt-1 text-sm text-slate-600">{m.descripcion}</p>}
                    <p className="mt-1 text-xs text-slate-500">
                      Aportado por {m.autorNombre} · {formatFecha(m.creadoEn)} · {formatBytes(m.tamanoBytes)}
                    </p>
                  </div>
                  <button
                    type="button"
                    className="btn-secondary shrink-0"
                    disabled={abriendoId === m.id}
                    onClick={() => exigirSesion(() => abrir(m.id))}
                  >
                    {abriendoId === m.id ? (
                      <LoaderCircle className="h-4 w-4 animate-spin" aria-hidden="true" />
                    ) : (
                      <Download className="h-4 w-4" aria-hidden="true" />
                    )}
                    Descargar
                  </button>
                </li>
              )
            })}
          </ul>
        )}
        {!autenticado && materiales.length > 0 && (
          <p className="mt-4 text-center text-sm text-slate-500">Inicia sesión para descargar los archivos.</p>
        )}
      </div>

      <SubirMaterialModal abierto={modalAbierto} materia={materia} onCerrar={() => setModalAbierto(false)} />
    </div>
  )
}
