import { useCallback, useEffect, useRef, useState } from 'react'
import { mensajeError } from '../utils/format.js'

/**
 * Ejecuta una consulta al backend y expone { datos, cargando, error, recargar, setDatos }.
 * Ignora respuestas de consultas antiguas si las dependencias cambian antes de que terminen.
 */
export default function useConsulta(funcion, dependencias = [], { habilitada = true, inicial = null } = {}) {
  const [datos, setDatos] = useState(inicial)
  const [cargando, setCargando] = useState(habilitada)
  const [error, setError] = useState(null)
  const idConsulta = useRef(0)
  const funcionRef = useRef(funcion)
  funcionRef.current = funcion

  const ejecutar = useCallback(async () => {
    idConsulta.current += 1
    const id = idConsulta.current
    setCargando(true)
    setError(null)
    try {
      const resultado = await funcionRef.current()
      if (id === idConsulta.current) setDatos(resultado)
    } catch (e) {
      if (id === idConsulta.current) setError(mensajeError(e))
    } finally {
      if (id === idConsulta.current) setCargando(false)
    }
  }, [])

  useEffect(() => {
    if (!habilitada) {
      setCargando(false)
      return
    }
    ejecutar()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [habilitada, ejecutar, ...dependencias])

  return { datos, cargando, error, recargar: ejecutar, setDatos }
}
