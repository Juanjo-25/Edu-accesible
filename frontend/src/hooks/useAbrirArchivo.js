import { useState } from 'react'
import { materialesApi } from '../api/services.js'
import { useToast } from '../context/ToastContext.jsx'
import { mensajeError } from '../utils/format.js'

/**
 * Pide al backend la URL firmada de Supabase Storage y la abre.
 * - descarga: navega a la URL (el servidor responde como adjunto, la página no cambia).
 * - vista previa: abre una pestaña en el mismo clic (evita el bloqueador de ventanas emergentes).
 */
export default function useAbrirArchivo() {
  const toast = useToast()
  const [abriendoId, setAbriendoId] = useState(null)

  const abrir = async (materialId, { vista = false } = {}) => {
    const pestana = vista ? window.open('', '_blank') : null
    setAbriendoId(materialId)
    try {
      const { url } = await materialesApi.urlDescarga(materialId, vista)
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
