import { useState } from 'react'
import { materialesApi } from '../api/services.js'
import { useToast } from '../context/ToastContext.jsx'
import { mensajeError } from '../utils/format.js'

/**
 * Pide al backend la URL firmada de Supabase Storage y la abre.
 * - descarga: navega a la URL (el servidor responde como adjunto, la página no cambia).
 * - vista previa: abre una pestaña en el mismo clic (evita el bloqueador de ventanas emergentes).
 *
 * obtenerUrl(id, vista) permite reutilizarlo para otros archivos (p. ej. la hoja de vida de un asesor).
 */
export default function useAbrirArchivo(obtenerUrl = materialesApi.urlDescarga) {
  const toast = useToast()
  const [abriendoId, setAbriendoId] = useState(null)

  const abrir = async (id, { vista = false } = {}) => {
    const pestana = vista ? window.open('', '_blank') : null
    setAbriendoId(id)
    try {
      const { url } = await obtenerUrl(id, vista)
      if (pestana) {
        pestana.opener = null
        pestana.location.href = url
      } else {
        window.location.assign(url)
      }
    } catch (e) {
      pestana?.close()
      toast.error(mensajeError(e, 'No fue posible obtener el archivo.'))
    } finally {
      setAbriendoId(null)
    }
  }

  return { abrir, abriendoId }
}
