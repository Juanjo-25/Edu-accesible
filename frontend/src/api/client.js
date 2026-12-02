import axios from 'axios'
import { almacenamiento, TOKEN_KEY, USUARIO_KEY } from './storage.js'

/** URL del backend Java. En Vercel se configura con la variable VITE_API_URL. */
export const API_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/+$/, '')

/** Evento global que avisa al AuthContext que el token expiró o fue invalidado. */
export const EVENTO_SESION_EXPIRADA = 'banco-estudio:sesion-expirada'

const api = axios.create({
  baseURL: `${API_URL}/api`,
  // La generación de quizzes con IA puede tardar; el resto responde en milisegundos.
  timeout: 120_000,
  headers: { Accept: 'application/json' },
})

// Interceptor de petición: adjunta el JWT a cada llamada.
api.interceptors.request.use((config) => {
  const token = almacenamiento.leer(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Interceptor de respuesta: si el backend responde 401 con un token guardado, la sesión ya no es válida.
api.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    const status = error.response?.status
    const esLogin = error.config?.url?.includes('/auth/login')
    if (status === 401 && !esLogin && almacenamiento.leer(TOKEN_KEY)) {
      almacenamiento.borrar(TOKEN_KEY)
      almacenamiento.borrar(USUARIO_KEY)
      window.dispatchEvent(new CustomEvent(EVENTO_SESION_EXPIRADA))
    }
    return Promise.reject(error)
  },
)

export default api
