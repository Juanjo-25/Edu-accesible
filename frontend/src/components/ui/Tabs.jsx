import { useRef } from 'react'

/**
 * Pestañas accesibles (role="tablist") con navegación por flechas.
 * tabs: [{ id, etiqueta, icono?, contador? }]
 */
export default function Tabs({ tabs, activa, onCambiar, etiqueta = 'Secciones' }) {
  const refs = useRef({})

  const moverFoco = (indice) => {
    const destino = tabs[(indice + tabs.length) % tabs.length]
    onCambiar(destino.id)
    refs.current[destino.id]?.focus()
  }

  return (
    <div role="tablist" aria-label={etiqueta} className="flex gap-1 overflow-x-auto border-b border-slate-200">
      {tabs.map(({ id, etiqueta: texto, icono: Icono, contador }, indice) => {
        const seleccionada = id === activa
        return (
          <button
            key={id}
            ref={(el) => {
              refs.current[id] = el
            }}
            type="button"
            role="tab"
            id={`tab-${id}`}
            aria-selected={seleccionada}
            aria-controls={`panel-${id}`}
            tabIndex={seleccionada ? 0 : -1}
            onClick={() => onCambiar(id)}
            onKeyDown={(e) => {
              if (e.key === 'ArrowRight') moverFoco(indice + 1)
              if (e.key === 'ArrowLeft') moverFoco(indice - 1)
            }}
            className={`-mb-px inline-flex shrink-0 items-center gap-2 border-b-2 px-4 py-3 text-sm font-semibold transition ${
              seleccionada
                ? 'border-brand-600 text-brand-700'
                : 'border-transparent text-slate-500 hover:border-slate-300 hover:text-slate-700'
            }`}
          >
            {Icono && <Icono className="h-4 w-4" aria-hidden="true" />}
            {texto}
            {contador !== undefined && contador !== null && (
              <span
                className={`rounded-full px-2 py-0.5 text-xs ${
                  seleccionada ? 'bg-brand-100 text-brand-700' : 'bg-slate-100 text-slate-600'
                }`}
              >
                {contador}
              </span>
            )}
          </button>
        )
      })}
    </div>
  )
}

export function PanelTab({ id, children }) {
  return (
    <div role="tabpanel" id={`panel-${id}`} aria-labelledby={`tab-${id}`} className="pt-6">
      {children}
    </div>
  )
}
