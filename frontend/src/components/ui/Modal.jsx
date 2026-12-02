import { useEffect, useId, useRef } from 'react'
import { X } from 'lucide-react'

/**
 * Diálogo accesible: cierra con Escape o clic en el fondo, enfoca su contenido y bloquea el scroll.
 */
export default function Modal({ abierto, titulo, descripcion, onCerrar, children, ancho = 'max-w-lg' }) {
  const idTitulo = useId()
  const panel = useRef(null)
  // Ref para no re-ejecutar el efecto (y robar el foco) cada vez que el padre re-renderiza.
  const onCerrarRef = useRef(onCerrar)
  onCerrarRef.current = onCerrar

  useEffect(() => {
    if (!abierto) return undefined
    const anterior = document.activeElement
    const overflowAnterior = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    const enfocable = panel.current?.querySelector('input, textarea, select, button:not([data-cerrar])')
    ;(enfocable ?? panel.current)?.focus()

    const alPresionar = (evento) => {
      if (evento.key === 'Escape') onCerrarRef.current()
    }
    document.addEventListener('keydown', alPresionar)
    return () => {
      document.removeEventListener('keydown', alPresionar)
      document.body.style.overflow = overflowAnterior
      anterior?.focus?.()
    }
  }, [abierto])

  if (!abierto) return null

  return (
    <div className="fixed inset-0 z-50 flex items-end justify-center p-0 sm:items-center sm:p-4">
      <div className="absolute inset-0 bg-slate-900/50 backdrop-blur-sm" onClick={onCerrar} aria-hidden="true" />
      <div
        ref={panel}
        role="dialog"
        aria-modal="true"
        aria-labelledby={idTitulo}
        tabIndex={-1}
        className={`relative max-h-[92vh] w-full ${ancho} overflow-y-auto rounded-t-2xl bg-white p-6 shadow-xl sm:rounded-2xl`}
      >
        <div className="mb-4 flex items-start justify-between gap-4">
          <div>
            <h2 id={idTitulo} className="text-lg font-bold text-slate-900">
              {titulo}
            </h2>
            {descripcion && <p className="mt-1 text-sm text-slate-500">{descripcion}</p>}
          </div>
          <button type="button" data-cerrar onClick={onCerrar} className="btn-ghost -mr-2 -mt-1 p-2">
            <X className="h-5 w-5" aria-hidden="true" />
            <span className="sr-only">Cerrar</span>
          </button>
        </div>
        {children}
      </div>
    </div>
  )
}
