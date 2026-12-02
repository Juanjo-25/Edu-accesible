import { Link } from 'react-router-dom'
import { Eye, FileText, LoaderCircle } from 'lucide-react'
import { materialesApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import useAbrirArchivo from '../../hooks/useAbrirArchivo.js'
import { formatBytes, formatFecha } from '../../utils/format.js'
import { EstadoBadge, TipoBadge } from '../ui/Badges.jsx'
import Alerta from '../ui/Alerta.jsx'
import EstadoVacio from '../ui/EstadoVacio.jsx'
import Spinner from '../ui/Spinner.jsx'

export default function MisAportes() {
  const { datos: aportes, cargando, error, recargar } = useConsulta(() => materialesApi.misAportes(), [], { inicial: [] })
  const { abrir, abriendoId } = useAbrirArchivo()

  const resumen = (aportes ?? []).reduce(
    (acumulado, a) => ({ ...acumulado, [a.estado]: (acumulado[a.estado] ?? 0) + 1 }),
    {},
  )

  return (
    <section className="card p-6" aria-labelledby="titulo-aportes">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 id="titulo-aportes" className="titulo-seccion">
          Mis aportes
        </h2>
        {aportes?.length > 0 && (
          <p className="text-sm text-slate-500">
            {resumen.APROBADO ?? 0} aprobados · {resumen.PENDIENTE ?? 0} pendientes · {resumen.RECHAZADO ?? 0} rechazados
          </p>
        )}
      </div>

      <div className="mt-4">
        {cargando && <Spinner texto="Cargando tus aportes..." />}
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
        {!cargando && !error && aportes.length === 0 && (
          <EstadoVacio
            icono={FileText}
            titulo="Aún no has subido materiales"
            descripcion="Busca una materia en el catálogo y comparte tus talleres, parciales o fórmulas."
          >
            <Link to="/asignaturas" className="btn-primary">
              Ir al catálogo
            </Link>
          </EstadoVacio>
        )}
        {!cargando && !error && aportes.length > 0 && (
          <ul className="divide-y divide-slate-100">
            {aportes.map((a) => (
              <li key={a.id} className="flex flex-col gap-3 py-4 sm:flex-row sm:items-center">
                <div className="min-w-0 flex-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <EstadoBadge estado={a.estado} />
                    <TipoBadge tipo={a.tipo} />
                    <span className="font-semibold text-slate-900">{a.titulo}</span>
                  </div>
                  <p className="mt-1 text-xs text-slate-500">
                    <Link to={`/asignaturas/${a.materiaId}`} className="font-medium text-brand-600 hover:underline">
                      {a.materiaCodigo} · {a.materiaNombre}
                    </Link>{' '}
                    · {formatFecha(a.creadoEn)} · {formatBytes(a.tamanoBytes)}
                  </p>
                  {a.estado === 'RECHAZADO' && a.motivoRechazo && (
                    <p className="mt-1 text-xs text-rose-700">
                      <strong>Motivo del rechazo:</strong> {a.motivoRechazo}
                    </p>
                  )}
                </div>
                <button
                  type="button"
                  className="btn-secondary btn-sm shrink-0"
                  onClick={() => abrir(a.id, { vista: true })}
                  disabled={abriendoId === a.id}
                >
                  {abriendoId === a.id ? (
                    <LoaderCircle className="h-3.5 w-3.5 animate-spin" aria-hidden="true" />
                  ) : (
                    <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                  )}
                  Ver archivo
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  )
}
