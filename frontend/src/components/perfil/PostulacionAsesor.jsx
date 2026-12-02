import { useState } from 'react'
import { Clock, GraduationCap } from 'lucide-react'
import { asesoresApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import { useToast } from '../../context/ToastContext.jsx'
import { formatFecha, formatTarifa } from '../../utils/format.js'
import { EstadoBadge } from '../ui/Badges.jsx'
import Alerta from '../ui/Alerta.jsx'
import Spinner from '../ui/Spinner.jsx'
import FormularioTutoria from './FormularioTutoria.jsx'

/** Sección del ESTUDIANTE para postularse como ASESOR y seguir el estado de su solicitud. */
export default function PostulacionAsesor() {
  const toast = useToast()
  const { datos: solicitud, cargando, error, setDatos } = useConsulta(() => asesoresApi.miSolicitud())
  const [mostrarFormulario, setMostrarFormulario] = useState(false)

  const postular = async (payload) => {
    const { activo: _activo, ...datos } = payload
    const creada = await asesoresApi.postularse(datos)
    setDatos(creada)
    setMostrarFormulario(false)
    toast.exito('¡Postulación enviada! El Administrador Jefe la revisará pronto.')
  }

  return (
    <section className="card p-6" aria-labelledby="titulo-postulacion">
      <div className="flex items-start gap-4">
        <span className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600">
          <GraduationCap className="h-6 w-6" aria-hidden="true" />
        </span>
        <div>
          <h2 id="titulo-postulacion" className="titulo-seccion">
            Conviértete en asesor
          </h2>
          <p className="text-sm text-slate-500">
            Comparte tu experiencia, define tu tarifa por hora y recibe estudiantes de las materias que dominas.
          </p>
        </div>
      </div>

      <div className="mt-5">
        {cargando && <Spinner texto="Consultando tu postulación..." />}
        {!cargando && error && <Alerta tipo="error">{error}</Alerta>}

        {!cargando && !error && solicitud?.estado === 'PENDIENTE' && (
          <div className="rounded-xl border border-amber-200 bg-amber-50 p-5">
            <div className="flex flex-wrap items-center gap-2">
              <Clock className="h-5 w-5 text-amber-600" aria-hidden="true" />
              <p className="font-semibold text-amber-900">Tu postulación está en revisión</p>
              <EstadoBadge estado={solicitud.estado} />
            </div>
            <p className="mt-2 text-sm text-amber-900">
              Enviada el {formatFecha(solicitud.creadoEn)} · Tarifa propuesta{' '}
              <strong>{formatTarifa(solicitud.tarifaHora, solicitud.moneda)}/hora</strong> ·{' '}
              {solicitud.materias.map((m) => m.nombre).join(', ')}
            </p>
          </div>
        )}

        {!cargando && !error && solicitud?.estado === 'APROBADA' && (
          <Alerta tipo="exito" titulo="¡Tu postulación fue aprobada!">
            Ya eres asesor verificado. Recarga la página para administrar tu perfil de tutoría.
          </Alerta>
        )}

        {!cargando && !error && solicitud?.estado === 'RECHAZADA' && !mostrarFormulario && (
          <Alerta
            tipo="aviso"
            titulo="Tu última postulación fue rechazada"
            accion={
              <button type="button" className="btn-secondary btn-sm" onClick={() => setMostrarFormulario(true)}>
                Postularme de nuevo
              </button>
            }
          >
            {solicitud.motivoRechazo ? `Motivo: ${solicitud.motivoRechazo}` : 'Puedes mejorar tu perfil y volver a intentarlo.'}
          </Alerta>
        )}

        {!cargando && !error && (!solicitud || mostrarFormulario) && (
          <FormularioTutoria
            onEnviar={postular}
            textoBoton="Enviar postulación"
            valoresIniciales={
              solicitud
                ? {
                    descripcion: solicitud.descripcion,
                    tarifaHora: solicitud.tarifaHora,
                    moneda: solicitud.moneda,
                    tipoContacto: solicitud.tipoContacto,
                    contacto: solicitud.contacto,
                    materias: solicitud.materias,
                  }
                : undefined
            }
          />
        )}
      </div>
    </section>
  )
}
