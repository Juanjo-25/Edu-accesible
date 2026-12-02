import { useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { Check, CircleCheck, CircleX, Clock, Eye, FileText, LoaderCircle, ShieldCheck, X } from 'lucide-react'
import { moderacionApi } from '../api/services.js'
import useConsulta from '../hooks/useConsulta.js'
import useAbrirArchivo from '../hooks/useAbrirArchivo.js'
import { useToast } from '../context/ToastContext.jsx'
import { formatBytes, formatFecha, mensajeError } from '../utils/format.js'
import Tabs, { PanelTab } from '../components/ui/Tabs.jsx'
import { EstadoBadge, TipoBadge } from '../components/ui/Badges.jsx'
import Alerta from '../components/ui/Alerta.jsx'
import EstadoVacio from '../components/ui/EstadoVacio.jsx'
import Spinner from '../components/ui/Spinner.jsx'
import MotivoModal from '../components/ui/MotivoModal.jsx'

const ESTADOS = ['PENDIENTE', 'APROBADO', 'RECHAZADO']

export default function ModeracionPage() {
  const toast = useToast()
  const [params, setParams] = useSearchParams()
  const estado = ESTADOS.includes(params.get('estado')) ? params.get('estado') : 'PENDIENTE'
  const { datos: materiales, cargando, error, recargar, setDatos } = useConsulta(() => moderacionApi.listar(estado), [estado], {
    inicial: [],
  })
  const { abrir, abriendoId } = useAbrirArchivo()
  const [procesandoId, setProcesandoId] = useState(null)
  const [aRechazar, setARechazar] = useState(null)

  const quitarDeLaLista = (id) => setDatos((actuales) => actuales.filter((m) => m.id !== id))

  const aprobar = async (material) => {
    setProcesandoId(material.id)
    try {
      await moderacionApi.aprobar(material.id)
      quitarDeLaLista(material.id)
      toast.exito(`“${material.titulo}” fue aprobado y ya es público.`)
    } catch (e) {
      toast.error(mensajeError(e))
    } finally {
      setProcesandoId(null)
    }
  }

  const rechazar = async (motivo) => {
    const material = aRechazar
    setProcesandoId(material.id)
    try {
      await moderacionApi.rechazar(material.id, motivo)
      quitarDeLaLista(material.id)
      toast.info(`“${material.titulo}” fue rechazado.`)
      setARechazar(null)
    } catch (e) {
      toast.error(mensajeError(e))
    } finally {
      setProcesandoId(null)
    }
  }

  return (
    <section className="contenedor py-10">
      <header className="flex items-start gap-4">
        <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-violet-100 text-violet-700">
          <ShieldCheck className="h-6 w-6" aria-hidden="true" />
        </span>
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Panel de moderación</h1>
          <p className="mt-1 text-slate-500">
            Revisa cada aporte antes de publicarlo. Solo el contenido APROBADO es público y alimenta al Agente de IA.
          </p>
        </div>
      </header>

      <div className="mt-8">
        <Tabs
          etiqueta="Estados de moderación"
          activa={estado}
          onCambiar={(nuevo) => setParams(nuevo === 'PENDIENTE' ? {} : { estado: nuevo }, { replace: true })}
          tabs={[
            { id: 'PENDIENTE', etiqueta: 'Pendientes', icono: Clock, contador: estado === 'PENDIENTE' && !cargando ? materiales.length : undefined },
            { id: 'APROBADO', etiqueta: 'Aprobados', icono: CircleCheck },
            { id: 'RECHAZADO', etiqueta: 'Rechazados', icono: CircleX },
          ]}
        />
        <PanelTab id={estado}>
          {cargando && <Spinner texto="Cargando bandeja..." />}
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
              icono={estado === 'PENDIENTE' ? CircleCheck : FileText}
              titulo={estado === 'PENDIENTE' ? '¡Bandeja al día!' : 'No hay materiales en este estado'}
              descripcion={estado === 'PENDIENTE' ? 'No hay aportes esperando revisión.' : undefined}
            />
          )}
          {!cargando && !error && materiales.length > 0 && (
            <ul className="grid gap-4">
              {materiales.map((m) => (
                <li key={m.id} className="card p-5">
                  <div className="flex flex-col gap-4 lg:flex-row lg:items-start">
                    <div className="min-w-0 flex-1">
                      <div className="flex flex-wrap items-center gap-2">
                        <EstadoBadge estado={m.estado} />
                        <TipoBadge tipo={m.tipo} />
                        <h2 className="text-lg font-semibold text-slate-900">{m.titulo}</h2>
                      </div>
                      {m.descripcion && <p className="mt-2 text-sm text-slate-600">{m.descripcion}</p>}
                      <dl className="mt-3 grid gap-x-6 gap-y-1 text-sm text-slate-600 sm:grid-cols-2">
                        <div>
                          <dt className="inline font-medium text-slate-500">Materia: </dt>
                          <dd className="inline">
                            <Link to={`/asignaturas/${m.materiaId}`} className="text-brand-600 hover:underline">
                              {m.materiaCodigo} · {m.materiaNombre}
                            </Link>
                          </dd>
                        </div>
                        <div>
                          <dt className="inline font-medium text-slate-500">Autor: </dt>
                          <dd className="inline">{m.autorNombre}</dd>
                        </div>
                        <div>
                          <dt className="inline font-medium text-slate-500">Archivo: </dt>
                          <dd className="inline">
                            {m.nombreArchivo} ({formatBytes(m.tamanoBytes)})
                          </dd>
                        </div>
                        <div>
                          <dt className="inline font-medium text-slate-500">Subido: </dt>
                          <dd className="inline">{formatFecha(m.creadoEn, true)}</dd>
                        </div>
                      </dl>
                      <p className={`mt-3 text-xs font-medium ${m.tieneTexto ? 'text-emerald-700' : 'text-amber-700'}`}>
                        {m.tieneTexto
                          ? '✓ Texto extraído con PDFBox: al aprobarlo alimentará al Agente de IA.'
                          : '⚠ Sin texto legible (imagen o PDF escaneado): se publicará pero no alimentará al Agente de IA.'}
                      </p>
                      {m.estado === 'RECHAZADO' && m.motivoRechazo && (
                        <p className="mt-2 text-sm text-rose-700">
                          <strong>Motivo:</strong> {m.motivoRechazo}
                        </p>
                      )}
                    </div>

                    <div className="flex shrink-0 flex-wrap gap-2 lg:flex-col">
                      <button
                        type="button"
                        className="btn-secondary"
                        onClick={() => abrir(m.id, { vista: true })}
                        disabled={abriendoId === m.id}
                      >
                        {abriendoId === m.id ? (
                          <LoaderCircle className="h-4 w-4 animate-spin" aria-hidden="true" />
                        ) : (
                          <Eye className="h-4 w-4" aria-hidden="true" />
                        )}
                        Vista previa
                      </button>
                      {m.estado === 'PENDIENTE' && (
                        <>
                          <button
                            type="button"
                            className="btn-success"
                            onClick={() => aprobar(m)}
                            disabled={procesandoId === m.id}
                          >
                            <Check className="h-4 w-4" aria-hidden="true" />
                            Aprobar
                          </button>
                          <button
                            type="button"
                            className="btn-danger"
                            onClick={() => setARechazar(m)}
                            disabled={procesandoId === m.id}
                          >
                            <X className="h-4 w-4" aria-hidden="true" />
                            Rechazar
                          </button>
                        </>
                      )}
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </PanelTab>
      </div>

      <MotivoModal
        abierto={Boolean(aRechazar)}
        titulo="Rechazar material"
        descripcion={aRechazar ? `“${aRechazar.titulo}” de ${aRechazar.autorNombre}` : ''}
        enviando={Boolean(aRechazar) && procesandoId === aRechazar?.id}
        onCerrar={() => setARechazar(null)}
        onConfirmar={rechazar}
      />
    </section>
  )
}
