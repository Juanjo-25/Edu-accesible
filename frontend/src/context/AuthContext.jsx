import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api/services.js'
import { EVENTO_SESION_EXPIRADA } from '../api/client.js'
import { almacenamiento, leerUsuarioGuardado, TOKEN_KEY, USUARIO_KEY } from '../api/storage.js'
import { tieneRol } from '../utils/roles.js'
import { useToast } from './ToastContext.jsx'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const toast = useToast()
  const [token, setToken] = useState(() => almacenamiento.leer(TOKEN_KEY))
  const [usuario, setUsuario] = useState(() => leerUsuarioGuardado())
  // Mientras se valida el token guardado contra /auth/me, las rutas protegidas esperan.
  const [verificando, setVerificando] = useState(() => Boolean(almacenamiento.leer(TOKEN_KEY)))

  const guardarUsuario = useCallback((nuevoUsuario) => {
    setUsuario(nuevoUsuario)
    almacenamiento.guardar(USUARIO_KEY, JSON.stringify(nuevoUsuario))
  }, [])

  const guardarSesion = useCallback(
    (respuestaAuth) => {
      almacenamiento.guardar(TOKEN_KEY, respuestaAuth.token)
      setToken(respuestaAuth.token)
      guardarUsuario(respuestaAuth.usuario)
      return respuestaAuth.usuario
    },
    [guardarUsuario],
  )

  const logout = useCallback(() => {
    almacenamiento.borrar(TOKEN_KEY)
    almacenamiento.borrar(USUARIO_KEY)
    setToken(null)
    setUsuario(null)
  }, [])

  // Al cargar la app: confirma que el token sigue vigente y trae el rol ACTUAL (pudo cambiar).
  useEffect(() => {
    if (!almacenamiento.leer(TOKEN_KEY)) {
      setVerificando(false)
      return
    }
    authApi
      .me()
      .then(guardarUsuario)
      .catch(() => {
        /* Un 401 ya lo maneja el interceptor; un error de red conserva la sesión local. */
      })
      .finally(() => setVerificando(false))
  }, [guardarUsuario])

  // El interceptor de Axios avisa cuando el backend rechaza el token.
  useEffect(() => {
    const alExpirar = () => {
      setToken(null)
      setUsuario(null)
      toast.info('Tu sesión expiró. Inicia sesión de nuevo.')
    }
    window.addEventListener(EVENTO_SESION_EXPIRADA, alExpirar)
    return () => window.removeEventListener(EVENTO_SESION_EXPIRADA, alExpirar)
  }, [toast])

  const login = useCallback(
    async (email, password) => guardarSesion(await authApi.login(email, password)),
    [guardarSesion],
  )

  const registro = useCallback(async (payload) => guardarSesion(await authApi.registro(payload)), [guardarSesion])

  const refrescarUsuario = useCallback(async () => {
    const actualizado = await authApi.me()
    guardarUsuario(actualizado)
    return actualizado
  }, [guardarUsuario])

  const valor = useMemo(
    () => ({
      usuario,
      token,
      autenticado: Boolean(token && usuario),
      verificando,
      login,
      registro,
      logout,
      refrescarUsuario,
      tieneRol: (...roles) => Boolean(usuario && tieneRol(usuario.rol, ...roles)),
    }),
    [usuario, token, verificando, login, registro, logout, refrescarUsuario],
  )

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const contexto = useContext(AuthContext)
  if (!contexto) throw new Error('useAuth debe usarse dentro de <AuthProvider>')
  return contexto
}
