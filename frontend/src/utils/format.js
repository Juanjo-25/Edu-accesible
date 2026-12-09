const fechaCorta = new Intl.DateTimeFormat('es-CO', { day: 'numeric', month: 'short', year: 'numeric' })
const fechaHora = new Intl.DateTimeFormat('es-CO', {
  day: 'numeric',
  month: 'short',
  year: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
})

export function formatFecha(iso, conHora = false) {
  if (!iso) return ''
  const fecha = new Date(iso)
  if (Number.isNaN(fecha.getTime())) return ''
  return (conHora ? fechaHora : fechaCorta).format(fecha)
}

export function formatBytes(bytes) {
  if (!bytes && bytes !== 0) return ''
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

export function formatTarifa(monto, moneda) {
  const valor = Number(monto)
  if (Number.isNaN(valor)) return ''
  return new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: moneda || 'COP',
    maximumFractionDigits: moneda === 'USD' ? 2 : 0,
  }).format(valor)
}

const promedio = new Intl.NumberFormat('es-CO', { minimumFractionDigits: 1, maximumFractionDigits: 1 })

/** Promedio de estrellas con un decimal: 4.5 -> "4,5". */
export function formatPromedio(valor) {
  if (valor === null || valor === undefined || Number.isNaN(Number(valor))) return ''
  return promedio.format(Number(valor))
}

export function formatNumero(valor) {
  return new Intl.NumberFormat('es-CO').format(valor ?? 0)
}

export function iniciales(nombre = '') {
  return nombre
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((parte) => parte[0]?.toUpperCase())
    .join('')
}

/** Traduce el error de Axios al mensaje del backend (ApiError) o a uno amigable. */
export function mensajeError(error, porDefecto = 'Ocurrió un error inesperado. Intenta de nuevo.') {
  if (!error) return porDefecto
  if (error.code === 'ECONNABORTED') return 'El servidor tardó demasiado en responder. Intenta de nuevo.'
  if (!error.response) return 'No se pudo conectar con el servidor. Verifica tu conexión o que el backend esté activo.'
  const data = error.response.data
  if (data?.campos && typeof data.campos === 'object') {
    const detalles = Object.values(data.campos).filter(Boolean)
    if (detalles.length) return `${data.mensaje ?? 'Revisa los datos'}: ${detalles.join('. ')}`
  }
  return data?.mensaje || porDefecto
}

/** Errores por campo del backend ({ campos: { email: '...' } }) para mostrarlos bajo cada input. */
export function erroresDeCampos(error) {
  return error?.response?.data?.campos ?? {}
}
