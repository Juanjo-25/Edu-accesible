import { useState } from 'react'
import { Check, ClipboardList, X } from 'lucide-react'
import { adminApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import { useToast } from '../../context/ToastContext.jsx'
import { formatFecha, formatTarifa, mensajeError } from '../../utils/format.js'
import { EstadoBadge } from '../ui/Badges.jsx'
import Alerta from '../ui/Alerta.jsx'
import EstadoVacio from '../ui/EstadoVacio.jsx'
import Spinner from '../ui/Spinner.jsx'
import MotivoModal from '../ui/MotivoModal.jsx'

const FILTROS = [
  { valor: 'PENDIENTE', etiqueta: 'Pendientes' },
  { valor: 'APROBADA', etiqueta: 'Aprobadas' },
  { valor: 'RECHAZADA', etiqueta: 'Rechazadas' },
]

const ETIQUETA_CONTACTO = { WHATSAPP: 'WhatsApp', EMAIL: 'Correo', CALENDARIO: 'Calendario' }

export default function SolicitudesAsesor() {
  const toast = useToast()
  const [estado, setEstado] = useState('PENDIENTE')
  const { datos: solicitudes, cargando, error, recargar, setDatos } = useConsulta(() => adminApi.solicitudes(estado), [estado], {
    inicial: [],
  })
  const [procesandoId, setProcesandoId] = useState(null)
  const [aRechazar, setARechazar] = useState(null)

  const quitar = (id) => setDatos((actuales) => actuales.filter((s) => s.id !== id))

  const aprobar = async (solicitud) => {
    setProcesandoId(solicitud.id)
    try {
      await adminApi.aprobarSolicitud(solicitud.id)
      quitar(solicitud.id)
      toast.exito(`${solicitud.usuarioNombre} ahora es Asesor verificado.`)
    } catch (e) {
      toast.error(mensajeError(e))
    } finally {
      setProcesandoId(null)
    }
  }

  const rechazar = async (motivo) => {
    const solicitud = aRechazar
    setProcesandoId(solicitud.id)
    try {
      await adminApi.rechazarSolicitud(solicitud.id, motivo)
      quitar(solicitud.id)
      toast.info(`Postulación de ${solicitud.usuarioNombre} rechazada.`)
      setARechazar(null)
    } catch (e) {
      toast.error(mensajeError(e))
    } finally {
      setProcesandoId(null)
    }
  }

  return (
    <div>
      <div className="flex flex-wrap gap-2" role="group" aria-label="Filtrar postulaciones por estado">
        {FILTROS.map((f) => (
          <button
            key={f.valor}
            type="button"
            aria-pressed={estado === f.valor}
            onClick={() => setEstado(f.valor)}
            className={`rounded-full px-3.5 py-1.5 text-sm font-semibold transition ${
              estado === f.valor ? 'bg-slate-900 text-white' : 'bg-white text-slate-600 ring-1 ring-inset ring-slate-200 hover:bg-slate-50'
            }`}
          >
            {f.etiqueta}
          </button>
        ))}
      </div>

      <div className="mt-5">
        {cargando && <Spinner texto="Cargando postulaciones..." />}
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
        {!cargando && !error && solicitudes.length === 0 && (
          <EstadoVacio
            icono={ClipboardList}
            titulo={estado === 'PENDIENTE' ? 'No hay postulaciones pendientes' : 'Sin postulaciones en este estado'}
          />
        )}
        {!cargando && !error && solicitudes.length > 0 && (
          <ul className="grid gap-4 lg:grid-cols-2">
            {solicitudes.map((s) => (
              <li key={s.id} className="card flex flex-col p-5">
                <div className="flex items-start justify-between gap-3">
                  <div className="min-w-0">
                    <h3 className="font-semibold text-slate-900">{s.usuarioNombre}</h3>
                    <p className="truncate text-sm text-slate-500">{s.usuarioEmail}</p>
                  </div>
                  <EstadoBadge estado={s.estado} />
                </div>
                <p className="mt-3 whitespace-pre-line text-sm text-slate-700">{s.descripcion}</p>
                <dl className="mt-3 grid grid-cols-2 gap-2 text-sm">
                  <div className="rounded-lg bg-slate-50 px-3 py-2">
                    <dt className="text-xs text-slate-500">Tarifa propuesta</dt>
                    <dd className="font-semibold text-slate-900">
                      {formatTarifa(s.tarifaHora, s.moneda)}/h
                    </dd>
                  </div>
                  <div className="rounded-lg bg-slate-50 px-3 py-2">
                    <dt className="text-xs text-slate-500">{ETIQUETA_CONTACTO[s.tipoContacto]}</dt>
                    <dd className="truncate font-semibold text-slate-900">{s.contacto}</dd>
                  </div>
                </dl>
                <ul className="mt-3 flex flex-wrap gap-1.5" aria-label="Materias postuladas">
                  {s.materias.map((m) => (
                    <li key={m.id} className="badge bg-brand-50 text-brand-700">
                      {m.codigo} · {m.nombre}
                    </li>
                  ))}
                </ul>
                <p className="mt-3 text-xs text-slate-500">
                  Enviada el {formatFecha(s.creadoEn, true)}
                  {s.revisadoEn && ` · Revisada el ${formatFecha(s.revisadoEn, true)}`}
                </p>
                {s.motivoRechazo && (
                  <p className="mt-1 text-sm text-rose-700">
                    <strong>Motivo:</strong> {s.motivoRechazo}
                  </p>
                )}
                {s.estado === 'PENDIENTE' && (
                  <div className="mt-4 flex gap-2 border-t border-slate-100 pt-4">
                    <button
                      type="button"
                      className="btn-success flex-1"
                      onClick={() => aprobar(s)}
                      disabled={procesandoId === s.id}
                    >
                      <Check className="h-4 w-4" aria-hidden="true" />
                      Aprobar asesor
                    </button>
                    <button
                      type="button"
                      className="btn-danger flex-1"
                      onClick={() => setARechazar(s)}
                      disabled={procesandoId === s.id}
                    >
                      <X className="h-4 w-4" aria-hidden="true" />
                      Rechazar
                    </button>
                  </div>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>

      <MotivoModal
        abierto={Boolean(aRechazar)}
        titulo="Rechazar postulación"
        descripcion={aRechazar ? `${aRechazar.usuarioNombre} (${aRechazar.usuarioEmail})` : ''}
        enviando={Boolean(aRechazar) && procesandoId === aRechazar?.id}
        onCerrar={() => setARechazar(null)}
        onConfirmar={rechazar}
      />
    </div>
  )
}
