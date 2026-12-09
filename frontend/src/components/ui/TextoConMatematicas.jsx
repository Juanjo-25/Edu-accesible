import { useLayoutEffect, useRef } from 'react'
import { cargarMathJax } from '../../utils/mathjax.js'

const TIENE_FORMULA = /\\\(|\\\[/

/**
 * Texto que puede traer fórmulas LaTeX entre \( \) (en línea) o \[ \] (bloque), como las que escribe el
 * Agente de IA. Sin fórmulas se muestra tal cual. Con fórmulas lo procesa MathJax, que además genera la
 * lectura en voz y el explorador de expresiones para lectores de pantalla.
 */
export default function TextoConMatematicas({ texto, as = 'span', className }) {
  if (!texto || !TIENE_FORMULA.test(texto)) {
    const Etiqueta = as
    return <Etiqueta className={className}>{texto}</Etiqueta>
  }
  // key: si cambia el texto se monta un nodo nuevo, en lugar de reconciliar uno que MathJax ya modificó.
  return <TextoMathJax key={texto} texto={texto} as={as} className={className} />
}

function TextoMathJax({ texto, as: Etiqueta, className }) {
  const ref = useRef(null)

  useLayoutEffect(() => {
    const nodo = ref.current
    let vigente = true
    // textContent y no innerHTML: el texto viene del modelo y de materiales subidos; nunca se interpreta como HTML.
    // React no administra los hijos de este nodo, así que MathJax puede reemplazarlos sin conflictos.
    nodo.textContent = texto
    cargarMathJax()
      .then((MathJax) => (vigente ? MathJax.typesetPromise([nodo]) : null))
      .catch(() => {
        // Sin MathJax (CDN caído o bloqueado) queda visible el LaTeX como texto plano.
      })
    return () => {
      vigente = false
      const MathJax = window.MathJax
      if (MathJax?.typesetClear) MathJax.whenReady(() => MathJax.typesetClear([nodo]))
    }
  }, [texto])

  return <Etiqueta ref={ref} className={className} />
}
