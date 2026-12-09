import { useRef, useState } from 'react'
import { Eye, FileText, Trash2, Upload } from 'lucide-react'
import { asesoresApi } from '../../api/services.js'
import useAbrirArchivo from '../../hooks/useAbrirArchivo.js'
import { useToast } from '../../context/ToastContext.jsx'
import { CV_TAMANO_MAXIMO_BYTES } from '../../utils/constantes.js'
import { formatBytes, formatFecha, mensajeError } from '../../utils/format.js'
import Alerta from '../ui/Alerta.jsx'

/** Panel del ASESOR para publicar, reemplazar, ver o retirar su hoja de vida en PDF. */
export default function HojaDeVida({ perfil, onActualizado }) {
  const toast = useToast()
  const selector = useRef(null)
  const [progreso, setProgreso] = useState(null)
  const [borrando, setBorrando] = useState(false)
  const [error, setError] = useState('')
  const { abrir, abriendoId } = useAbrirArchivo(asesoresApi.urlCv)
  const cv = perfil.cv
  const ocupado = progreso !== null || borrando

  const alElegir = async (evento) => {
    const archivo = evento.target.files?.[0]
    evento.target.value = '' // permite volver a elegir el mismo archivo después de un error
    if (!archivo) return
    setError('')
    if (archivo.type !== 'application/pdf') {
      setError('La hoja de vida debe ser un archivo PDF.')
      return
    }
    if (archivo.size > CV_TAMANO_MAXIMO_BYTES) {
      setError(`El archivo pesa ${formatBytes(archivo.size)}; el máximo es 5 MB.`)
      return
    }
    setProgreso(0)
    try {
      const actualizado = await asesoresApi.subirCv(archivo, setProgreso)
      onActualizado(actualizado)
      toast.exito(cv ? 'Hoja de vida reemplazada.' : 'Hoja de vida publicada.')
    } catch (e) {
      setError(mensajeError(e, 'No fue posible subir tu hoja de vida.'))
    } finally {
      setProgreso(null)
    }
  }

  const retirar = async () => {
    if (!window.confirm('¿Retirar tu hoja de vida? Los estudiantes ya no podrán verla.')) return
    setError('')
    setBorrando(true)
    try {
      onActualizado(await asesoresApi.eliminarCv())
      toast.exito('Hoja de vida retirada.')
    } catch (e) {
      setError(mensajeError(e, 'No fue posible retirar tu hoja de vida.'))
    } finally {
      setBorrando(false)
    }
  }

  return (
    <section className="rounded-xl border border-slate-200 p-4" aria-labelledby="titulo-hoja-de-vida">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center">
        <div className="flex min-w-0 flex-1 items-start gap-3">
          <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-brand-50 text-brand-600">
            <FileText className="h-5 w-5" aria-hidden="true" />
          </span>
          <div className="min-w-0">
            <h3 id="titulo-hoja-de-vida" className="font-semibold text-slate-900">
              Hoja de vida
            </h3>
            {cv ? (
              <p className="truncate text-sm text-slate-600">
                {cv.nombreArchivo} · {formatBytes(cv.tamanoBytes)} · actualizada el {formatFecha(cv.actualizadoEn)}
              </p>
            ) : (
              <p className="text-sm text-slate-500">
                Sube tu CV en PDF (máx. 5 MB) para que los estudiantes conozcan tu formación y experiencia.
              </p>
            )}
          </div>
        </div>
        <div className="flex flex-wrap gap-2">
          {cv && (
            <button
              type="button"
              className="btn-secondary btn-sm"
              onClick={() => abrir(perfil.usuarioId, { vista: true })}
              disabled={ocupado || abriendoId === perfil.usuarioId}
            >
              <Eye className="h-4 w-4" aria-hidden="true" />
              Ver
            </button>
          )}
          <button
            type="button"
            className={cv ? 'btn-secondary btn-sm' : 'btn-primary btn-sm'}
            onClick={() => selector.current?.click()}
            disabled={ocupado}
          >
            <Upload className="h-4 w-4" aria-hidden="true" />
            {progreso !== null ? `Subiendo ${progreso}%` : cv ? 'Reemplazar' : 'Subir PDF'}
          </button>
          {cv && (
            <button type="button" className="btn-ghost btn-sm text-rose-600 hover:text-rose-700" onClick={retirar} disabled={ocupado}>
              <Trash2 className="h-4 w-4" aria-hidden="true" />
              {borrando ? 'Retirando...' : 'Retirar'}
            </button>
          )}
          <input
            ref={selector}
            type="file"
            accept="application/pdf"
            className="hidden"
            onChange={alElegir}
            aria-hidden="true"
            tabIndex={-1}
          />
        </div>
      </div>
      {progreso !== null && (
        <div
          className="mt-3 h-1.5 overflow-hidden rounded-full bg-slate-200"
          role="progressbar"
          aria-label="Progreso de la subida"
          aria-valuenow={progreso}
          aria-valuemin={0}
          aria-valuemax={100}
        >
          <div className="h-full bg-brand-600 transition-all" style={{ width: `${progreso}%` }} />
        </div>
      )}
      {error && (
        <Alerta tipo="error" className="mt-3">
          {error}
        </Alerta>
      )}
    </section>
  )
}
