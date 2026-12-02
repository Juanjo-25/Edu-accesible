import { createContext, useCallback, useContext, useMemo, useRef, useState } from 'react'
import { CircleAlert, CircleCheck, Info, X } from 'lucide-react'

const ToastContext = createContext(null)

const ESTILOS = {
  exito: { clase: 'border-emerald-200 bg-emerald-50 text-emerald-800', Icono: CircleCheck },
  error: { clase: 'border-rose-200 bg-rose-50 text-rose-800', Icono: CircleAlert },
  info: { clase: 'border-sky-200 bg-sky-50 text-sky-800', Icono: Info },
}

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])
  const contador = useRef(0)

  const cerrar = useCallback((id) => {
    setToasts((actuales) => actuales.filter((t) => t.id !== id))
  }, [])

  const mostrar = useCallback(
    (tipo, mensaje) => {
      contador.current += 1
      const id = contador.current
      setToasts((actuales) => [...actuales.slice(-3), { id, tipo, mensaje }])
      window.setTimeout(() => cerrar(id), tipo === 'error' ? 7000 : 4500)
    },
    [cerrar],
  )

  const api = useMemo(
    () => ({
      exito: (mensaje) => mostrar('exito', mensaje),
      error: (mensaje) => mostrar('error', mensaje),
      info: (mensaje) => mostrar('info', mensaje),
    }),
    [mostrar],
  )

  return (
    <ToastContext.Provider value={api}>
      {children}
      <div
        aria-live="polite"
        className="pointer-events-none fixed inset-x-0 bottom-4 z-[60] flex flex-col items-center gap-2 px-4 sm:items-end sm:px-6"
      >
        {toasts.map(({ id, tipo, mensaje }) => {
          const { clase, Icono } = ESTILOS[tipo]
          return (
            <div
              key={id}
              role={tipo === 'error' ? 'alert' : 'status'}
              className={`pointer-events-auto flex w-full max-w-sm items-start gap-3 rounded-xl border px-4 py-3 text-sm shadow-lg ${clase}`}
            >
              <Icono className="mt-0.5 h-5 w-5 shrink-0" aria-hidden="true" />
              <p className="flex-1">{mensaje}</p>
              <button type="button" onClick={() => cerrar(id)} className="rounded p-0.5 opacity-70 hover:opacity-100">
                <X className="h-4 w-4" aria-hidden="true" />
                <span className="sr-only">Cerrar notificación</span>
              </button>
            </div>
          )
        })}
      </div>
    </ToastContext.Provider>
  )
}

export function useToast() {
  const contexto = useContext(ToastContext)
  if (!contexto) throw new Error('useToast debe usarse dentro de <ToastProvider>')
  return contexto
}
