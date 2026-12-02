import { useEffect, useState } from 'react'

/** Retrasa la actualización de un valor (útil para buscadores que consultan el backend). */
export default function useDebounce(valor, milisegundos = 350) {
  const [retrasado, setRetrasado] = useState(valor)

  useEffect(() => {
    const temporizador = window.setTimeout(() => setRetrasado(valor), milisegundos)
    return () => window.clearTimeout(temporizador)
  }, [valor, milisegundos])

  return retrasado
}
