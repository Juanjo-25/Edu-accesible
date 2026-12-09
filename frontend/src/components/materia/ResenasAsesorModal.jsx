import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { MessageSquareText, Trash2 } from 'lucide-react'
import { calificacionesApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import { useAuth } from '../../context/AuthContext.jsx'
import { useToast } from '../../context/ToastContext.jsx'
import { ROLES } from '../../utils/roles.js'
import { formatFecha, formatPromedio, mensajeError } from '../../utils/format.js'
import Alerta from '../ui/Alerta.jsx'
import EstadoVacio from '../ui/EstadoVacio.jsx'
import Modal from '../ui/Modal.jsx'
import Spinner from '../ui/Spinner.jsx'
import { EstrellasLectura, SelectorEstrellas } from '../ui/Estrellas.jsx'

const MAXIMO_COMENTARIO = 1000

function textoResenas(total) {
  return total === 1 ? '1 reseña' : `${total} reseñas`
}

function Resumen({ datos }) {
  const { total, promedio, distribucion } = datos
  return (
    <div className="grid gap-5 rounded-xl bg-slate-50 p-4 sm:grid-cols-[auto_1fr] sm:items-center">
      <div className="text-center sm:pr-5">
        <p className="text-4xl font-extrabold text-slate-900">{total ? formatPromedio(promedio) : '—'}</p>
        <EstrellasLectura valor={promedio} tamano="h-5 w-5" />
        <p className="mt-1 text-xs text-slate-500">{total ? textoResenas(total) : 'Aún sin reseñas'}</p>
      </div>
      <ul className="space-y-1.5" aria-label="Reseñas por cantidad de estrellas">
        {[5, 4, 3, 2, 1].map((estrellas) => {
          const cantidad = distribucion?.[estrellas] ?? 0
          const ancho = total ? Math.round((cantidad * 100) / total) : 0
          return (
            <li key={estrellas} className="flex items-center gap-2 text-xs text-slate-600">
              <span className="w-16 shrink-0">
                {estrellas} {estrellas === 1 ? 'estrella' : 'estrellas'}
              </span>
              <span className="h-2 flex-1 overflow-hidden rounded-full bg-slate-200" aria-hidden="true">
                <span className="block h-full rounded-full bg-amber-400" style={{ width: `${ancho}%` }} />
              </span>
              <span className="w-6 shrink-0 text-right tabular-nums">{cantidad}</span>
            </li>
          )
        })}
      </ul>
    </div>
  )
}

/** Formulario de la reseña propia: crea, edita o elimina. */
function MiResena({ asesor, onGuardada }) {
  const toast = useToast()
  const { datos: mia, cargando, error, setDatos, recargar } = useConsulta(
    () => calificacionesApi.mia(asesor.usuarioId),
    [asesor.usuarioId],
  )
  const [puntuacion, setPuntuacion] = useState(0)
  const [comentario, setComentario] = useState('')
  const [errorCampo, setErrorCampo] = useState('')
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    setPuntuacion(mia?.puntuacion ?? 0)
    setComentario(mia?.comentario ?? '')
  }, [mia])

  const nombre = asesor.nombre.split(' ')[0]

  const guardar = async (evento) => {
    evento.preventDefault()
    if (!puntuacion) {
      setErrorCampo('Elige de 1 a 5 estrellas.')
      return
    }
    setErrorCampo('')
    setEnviando(true)
    try {
      const guardada = await calificacionesApi.guardar(asesor.usuarioId, { puntuacion, comentario: comentario.trim() })
      toast.exito(mia ? 'Actualizamos tu reseña.' : '¡Gracias! Tu reseña quedó publicada.')
      setDatos(guardada)
      onGuardada()
    } catch (e) {
      toast.error(mensajeError(e, 'No fue posible guardar tu reseña.'))
    } finally {
      setEnviando(false)
    }
  }

  const eliminar = async () => {
    if (!window.confirm('¿Eliminar tu reseña? Podrás volver a calificar cuando quieras.')) return
    setEnviando(true)
    try {
      await calificacionesApi.eliminarMia(asesor.usuarioId)
      toast.exito('Eliminamos tu reseña.')
      setDatos(null)
      onGuardada()
    } catch (e) {
      toast.error(mensajeError(e, 'No fue posible eliminar tu reseña.'))
    } finally {
      setEnviando(false)
    }
  }

  if (cargando) return <Spinner texto="Cargando tu reseña..." />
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
    <form onSubmit={guardar} className="space-y-3 rounded-xl border border-slate-200 p-4" noValidate>
      <h3 className="font-semibold text-slate-900">{mia ? 'Tu reseña' : `¿Tomaste una asesoría con ${nombre}?`}</h3>
      <SelectorEstrellas
        valor={puntuacion}
        onCambiar={(n) => {
          setPuntuacion(n)
          setErrorCampo('')
        }}
        nombre={`puntuacion-${asesor.usuarioId}`}
        error={errorCampo}
        deshabilitado={enviando}
      />
      <div>
        <label htmlFor={`comentario-${asesor.usuarioId}`} className="label">
          Comentario <span className="font-normal text-slate-400">(opcional)</span>
        </label>
        <textarea
          id={`comentario-${asesor.usuarioId}`}
          rows={3}
          maxLength={MAXIMO_COMENTARIO}
          value={comentario}
          onChange={(e) => setComentario(e.target.value)}
          disabled={enviando}
          placeholder="¿Qué tal explica? ¿Fue puntual? ¿Te ayudó con el parcial?"
          className="input"
          aria-describedby={`comentario-ayuda-${asesor.usuarioId}`}
        />
        <p id={`comentario-ayuda-${asesor.usuarioId}`} className="ayuda">
          Se publica con tu nombre y la inicial de tu apellido. {comentario.length}/{MAXIMO_COMENTARIO}
        </p>
      </div>
      <div className="flex flex-wrap justify-end gap-2">
        {mia && (
          <button type="button" className="btn-ghost text-rose-600 hover:text-rose-700" onClick={eliminar} disabled={enviando}>
            <Trash2 className="h-4 w-4" aria-hidden="true" />
            Eliminar
          </button>
        )}
        <button type="submit" className="btn-primary" disabled={enviando}>
          {enviando ? 'Guardando...' : mia ? 'Actualizar reseña' : 'Publicar reseña'}
        </button>
      </div>
    </form>
  )
}

/** Reseñas de un asesor: resumen, la reseña propia (si aplica) y la lista completa. */
export default function ResenasAsesorModal({ abierto, asesor, onCerrar, onCambio }) {
  const { autenticado, usuario, tieneRol } = useAuth()
  const toast = useToast()
  const location = useLocation()
  const { datos, cargando, error, recargar } = useConsulta(
    () => calificacionesApi.deAsesor(asesor.usuarioId),
    [asesor.usuarioId],
    { habilitada: abierto },
  )
  const [retirandoId, setRetirandoId] = useState(null)

  const esPropio = usuario?.id === asesor.usuarioId
  const esModerador = autenticado && tieneRol(ROLES.SUB_ADMIN)

  const alCambiar = () => {
    recargar()
    onCambio?.()
  }

  const retirar = async (resena) => {
    if (!window.confirm(`¿Retirar la reseña de ${resena.autorNombre}? Esta acción no se puede deshacer.`)) return
    setRetirandoId(resena.id)
    try {
      await calificacionesApi.eliminarComoModerador(resena.id)
      toast.exito('Reseña retirada.')
      alCambiar()
    } catch (e) {
      toast.error(mensajeError(e, 'No fue posible retirar la reseña.'))
    } finally {
      setRetirandoId(null)
    }
  }

  return (
    <Modal abierto={abierto} titulo={`Reseñas de ${asesor.nombre}`} onCerrar={onCerrar} ancho="max-w-2xl">
      <div className="space-y-5">
        {cargando && !datos && <Spinner texto="Cargando reseñas..." />}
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
        {datos && <Resumen datos={datos} />}

        {!autenticado && (
          <Alerta tipo="info">
            <Link to="/login" state={{ from: location }} className="font-semibold underline">
              Inicia sesión
            </Link>{' '}
            para calificar a este asesor.
          </Alerta>
        )}
        {autenticado && esPropio && (
          <Alerta tipo="info">Así ven los estudiantes las reseñas de tu perfil. No puedes calificarte a ti mismo.</Alerta>
        )}
        {abierto && autenticado && !esPropio && <MiResena asesor={asesor} onGuardada={alCambiar} />}

        {datos &&
          (datos.calificaciones.length === 0 ? (
            <EstadoVacio
              icono={MessageSquareText}
              titulo="Todavía no hay reseñas"
              descripcion="Las reseñas ayudan a otros estudiantes a elegir con confianza."
            />
          ) : (
            <ul className="divide-y divide-slate-100" aria-label="Reseñas de estudiantes">
              {datos.calificaciones.map((r) => (
                <li key={r.id} className="py-4 first:pt-0">
                  <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
                    <p className="font-semibold text-slate-900">{r.autorNombre}</p>
                    <EstrellasLectura valor={r.puntuacion} />
                    <p className="text-xs text-slate-500">
                      {formatFecha(r.actualizadoEn)}
                      {r.actualizadoEn !== r.creadoEn && ' · editada'}
                    </p>
                    {esModerador && (
                      <button
                        type="button"
                        className="btn-ghost btn-sm ml-auto text-rose-600 hover:text-rose-700"
                        onClick={() => retirar(r)}
                        disabled={retirandoId === r.id}
                      >
                        <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
                        {retirandoId === r.id ? 'Retirando...' : 'Retirar'}
                        <span className="sr-only"> la reseña de {r.autorNombre}</span>
                      </button>
                    )}
                  </div>
                  {r.comentario && <p className="mt-1.5 whitespace-pre-line text-sm text-slate-600">{r.comentario}</p>}
                </li>
              ))}
            </ul>
          ))}
      </div>
    </Modal>
  )
}
