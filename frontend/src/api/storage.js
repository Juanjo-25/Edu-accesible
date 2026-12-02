/**
 * Acceso seguro a localStorage (puede fallar en modo privado o con almacenamiento bloqueado).
 */
export const TOKEN_KEY = 'banco_estudio_token'
export const USUARIO_KEY = 'banco_estudio_usuario'

export const almacenamiento = {
  leer(clave) {
    try {
      return window.localStorage.getItem(clave)
    } catch {
      return null
    }
  },
  guardar(clave, valor) {
    try {
      window.localStorage.setItem(clave, valor)
    } catch {
      /* almacenamiento no disponible: la sesión vive solo en memoria */
    }
  },
  borrar(clave) {
    try {
      window.localStorage.removeItem(clave)
    } catch {
      /* sin acción */
    }
  },
}

export function leerUsuarioGuardado() {
  const crudo = almacenamiento.leer(USUARIO_KEY)
  if (!crudo) return null
  try {
    return JSON.parse(crudo)
  } catch {
    return null
  }
}
