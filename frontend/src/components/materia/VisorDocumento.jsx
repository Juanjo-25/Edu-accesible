import { useEffect, useState } from 'react'
import { Download, ExternalLink, LoaderCircle, Smartphone } from 'lucide-react'
import Modal from '../ui/Modal.jsx'
import Alerta from '../ui/Alerta.jsx'
import Spinner from '../ui/Spinner.jsx'
import { TipoBadge } from '../ui/Badges.jsx'
import { materialesApi } from '../../api/services.js'
import useAbrirArchivo from '../../hooks/useAbrirArchivo.js'
import { formatBytes, mensajeError } from '../../utils/format.js'

// Chrome en Android no dibuja PDFs incrustados en la página: ahí se ofrece abrirlo en el lector del teléfono.
const ES_ANDROID = typeof navigator !== 'undefined' && /Android/i.test(navigator.userAgent)

/**
 * Muestra un material dentro de la página (PDF con el visor del navegador o imagen) sin descargarlo.
 * Usa la URL firmada de Supabase Storage en modo "vista" (sin Content-Disposition: attachment).
 */
export default function VisorDocumento({ material, onCerrar }) {
  const abierto = Boolean(material)
  const [url, setUrl] = useState(null)
  const [error, setError] = useState('')
  const { abrir: descargar, abriendoId } = useAbrirArchivo()

  useEffect(() => {
    if (!material) return undefined
    let vigente = true
    setUrl(null)
    setError('')
    materialesApi
      .urlDescarga(material.id, true)
      .then((respuesta) => vigente && setUrl(respuesta.url))
      .catch((e) => vigente && setError(mensajeError(e, 'No fue posible cargar el documento.')))
    return () => {
      vigente = false
    }
  }, [material])

  if (!abierto) return null

  const esImagen = material.contentType?.startsWith('image/')
  const descargando = abriendoId === material.id

  return (
    <Modal abierto={abierto} onCerrar={onCerrar} titulo={material.titulo} ancho="max-w-6xl">
      <div className="-mt-2 mb-4 flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-2 text-sm text-slate-500">
          {material.tipo && <TipoBadge tipo={material.tipo} />}
          <span>
            {material.docenteNombre && <>Docente: {material.docenteNombre} · </>}
            {material.nombreArchivo} · {formatBytes(material.tamanoBytes)}
          </span>
        </div>
        <div className="flex flex-wrap gap-2">
          {url && (
            <a href={url} target="_blank" rel="noopener noreferrer" className="btn-secondary btn-sm">
              <ExternalLink className="h-3.5 w-3.5" aria-hidden="true" />
              Abrir en pestaña nueva
            </a>
          )}
          <button
            type="button"
            className="btn-primary btn-sm"
            onClick={() => descargar(material.id)}
            disabled={descargando}
          >
            {descargando ? (
              <LoaderCircle className="h-3.5 w-3.5 animate-spin" aria-hidden="true" />
            ) : (
              <Download className="h-3.5 w-3.5" aria-hidden="true" />
            )}
            Descargar
          </button>
        </div>
      </div>

      <div className="flex h-[70vh] items-center justify-center overflow-hidden rounded-xl border border-slate-200 bg-slate-100">
        {!url && !error && <Spinner texto="Cargando documento..." />}

        {error && (
          <div className="max-w-md p-6">
            <Alerta tipo="error">{error}</Alerta>
          </div>
        )}

        {url && esImagen && (
          <img src={url} alt={material.titulo} className="max-h-full max-w-full object-contain" />
        )}

        {url && !esImagen && ES_ANDROID && (
          <div className="max-w-sm p-6 text-center">
            <Smartphone className="mx-auto h-10 w-10 text-slate-400" aria-hidden="true" />
            <p className="mt-3 text-sm text-slate-600">
              En este teléfono el PDF se ve mejor en su lector. Ábrelo en una pestaña nueva o descárgalo.
            </p>
            <a href={url} target="_blank" rel="noopener noreferrer" className="btn-primary mt-4">
              <ExternalLink className="h-4 w-4" aria-hidden="true" />
              Abrir el PDF
            </a>
          </div>
        )}

        {url && !esImagen && !ES_ANDROID && (
          <iframe src={url} title={`Documento: ${material.titulo}`} className="h-full w-full bg-white" />
        )}
      </div>

      {url && !esImagen && !ES_ANDROID && (
        <p className="mt-2 text-center text-xs text-slate-500">
          ¿No se ve el documento?{' '}
          <a href={url} target="_blank" rel="noopener noreferrer" className="font-semibold text-brand-600 hover:underline">
            Ábrelo en una pestaña nueva
          </a>
          .
        </p>
      )}
    </Modal>
  )
}
