import { Link } from 'react-router-dom'
import { CalendarDays, Mail, MessageCircle, Users } from 'lucide-react'
import { asesoresApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import { useAuth } from '../../context/AuthContext.jsx'
import { ROLES } from '../../utils/roles.js'
import { formatTarifa, iniciales } from '../../utils/format.js'
import Alerta from '../ui/Alerta.jsx'
import EstadoVacio from '../ui/EstadoVacio.jsx'
import Spinner from '../ui/Spinner.jsx'

/** Construye el enlace directo con mensaje prellenado según el medio de contacto del asesor. */
export function enlaceContacto(asesor, materia) {
  const mensaje = `Hola ${asesor.nombre.split(' ')[0]}, te encontré en Banco de Estudio y me interesa una asesoría de ${materia.nombre} (${materia.codigo}).`
  switch (asesor.tipoContacto) {
    case 'WHATSAPP':
      return `${asesor.enlaceContacto}?text=${encodeURIComponent(mensaje)}`
    case 'EMAIL':
      return `${asesor.enlaceContacto}?subject=${encodeURIComponent(`Asesoría de ${materia.nombre}`)}&body=${encodeURIComponent(mensaje)}`
    default:
      return asesor.enlaceContacto
  }
}

const CONTACTO = {
  WHATSAPP: { etiqueta: 'Escribir por WhatsApp', icono: MessageCircle, clase: 'bg-emerald-600 hover:bg-emerald-700' },
  EMAIL: { etiqueta: 'Enviar correo', icono: Mail, clase: 'bg-sky-600 hover:bg-sky-700' },
  CALENDARIO: { etiqueta: 'Agendar sesión', icono: CalendarDays, clase: 'bg-violet-600 hover:bg-violet-700' },
}

export function TarjetaAsesor({ asesor, materia }) {
  const contacto = CONTACTO[asesor.tipoContacto] ?? CONTACTO.EMAIL
  const IconoContacto = contacto.icono
  return (
    <article className="card flex flex-col p-6">
      <div className="flex items-start gap-4">
        <span className="flex h-14 w-14 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-brand-500 to-violet-500 text-lg font-bold text-white">
          {iniciales(asesor.nombre)}
        </span>
        <div className="min-w-0 flex-1">
          <h3 className="text-lg font-bold text-slate-900">{asesor.nombre}</h3>
          <p className="text-xs font-semibold uppercase tracking-wide text-emerald-600">Asesor verificado</p>
        </div>
        <div className="text-right">
          <p className="text-2xl font-extrabold text-slate-900">{formatTarifa(asesor.tarifaHora, asesor.moneda)}</p>
          <p className="text-xs text-slate-500">por hora · {asesor.moneda}</p>
        </div>
      </div>
      <p className="mt-4 flex-1 text-sm text-slate-600">{asesor.descripcion}</p>
      {asesor.materias?.length > 0 && (
        <ul className="mt-4 flex flex-wrap gap-1.5" aria-label="Materias que dicta">
          {asesor.materias.map((m) => (
            <li key={m.id} className="badge bg-slate-100 text-slate-600">
              {m.codigo} · {m.nombre}
            </li>
          ))}
        </ul>
      )}
      {materia && (
        <a
          href={enlaceContacto(asesor, materia)}
          target="_blank"
          rel="noopener noreferrer"
          className={`btn mt-5 w-full py-2.5 text-white ${contacto.clase}`}
        >
          <IconoContacto className="h-4 w-4" aria-hidden="true" />
          {contacto.etiqueta}
        </a>
      )}
    </article>
  )
}

export default function AsesoresTab({ materia }) {
  const { autenticado, tieneRol, usuario } = useAuth()
  const { datos: asesores, cargando, error, recargar } = useConsulta(() => asesoresApi.deMateria(materia.id), [materia.id], {
    inicial: [],
  })
  const puedePostularse = !autenticado || usuario?.rol === ROLES.ESTUDIANTE

  if (cargando) return <Spinner texto="Buscando asesores..." />

  if (error) {
    return (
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
    )
  }

  return (
    <div>
      {asesores.length === 0 ? (
        <EstadoVacio
          icono={Users}
          titulo="Todavía no hay asesores para esta materia"
          descripcion="Los asesores son estudiantes y profesionales verificados por el Administrador Jefe."
        >
          {puedePostularse && (
            <Link to={autenticado ? '/perfil' : '/registro'} className="btn-primary">
              Postularme como asesor
            </Link>
          )}
        </EstadoVacio>
      ) : (
        <>
          <div className="grid gap-4 md:grid-cols-2">
            {asesores.map((a) => (
              <TarjetaAsesor key={a.usuarioId} asesor={a} materia={materia} />
            ))}
          </div>
          {puedePostularse && !tieneRol(ROLES.ASESOR) && (
            <p className="mt-6 text-center text-sm text-slate-500">
              ¿Dominas {materia.nombre}?{' '}
              <Link to={autenticado ? '/perfil' : '/registro'} className="font-semibold text-brand-600 hover:text-brand-700">
                Postúlate como asesor
              </Link>
            </p>
          )}
        </>
      )}
    </div>
  )
}
