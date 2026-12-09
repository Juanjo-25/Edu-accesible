// MathJax 4 se descarga de jsDelivr solo la primera vez que un texto trae fórmulas (~1 MB),
// así el resto de páginas no paga ese peso. La integridad (SRI) fija el archivo exacto de esta versión;
// si se actualiza VERSION hay que recalcularla:
//   curl -s <URL_MATHJAX> | openssl dgst -sha384 -binary | openssl base64 -A
const VERSION = '4.1.3'
const URL_MATHJAX = `https://cdn.jsdelivr.net/npm/mathjax@${VERSION}/tex-chtml.js`
const INTEGRIDAD = 'sha384-IgpmJyK7IVIVd18E1Ubslp9a1s6/6VBt9aJFbpzNIJPPMaxwEV7OxR/xY0hHbSck'

let carga = null

export function cargarMathJax() {
  if (carga) return carga
  carga = new Promise((resolve, reject) => {
    window.MathJax = {
      // Los mismos delimitadores que pide el prompt del Agente de IA. Sin $: choca con montos de dinero.
      tex: {
        inlineMath: [['\\(', '\\)']],
        displayMath: [['\\[', '\\]']],
      },
      // Lectura en voz y braille para lectores de pantalla, en español; sin esto anuncia cada fórmula como "math".
      options: {
        sre: { locale: 'es' },
        menuOptions: { settings: { roleDescription: 'fórmula' } },
      },
      // No recorrer la página entera al cargar: cada componente pide procesar solo su nodo.
      startup: { typeset: false },
    }
    const script = document.createElement('script')
    script.src = URL_MATHJAX
    script.integrity = INTEGRIDAD
    script.crossOrigin = 'anonymous'
    script.async = true
    script.onload = () => window.MathJax.startup.promise.then(() => resolve(window.MathJax), reject)
    script.onerror = () => {
      script.remove()
      carga = null
      reject(new Error('No se pudo cargar MathJax'))
    }
    document.head.appendChild(script)
  })
  return carga
}
