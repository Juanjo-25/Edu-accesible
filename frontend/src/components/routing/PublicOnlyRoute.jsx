import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.jsx'
import { rutaInicioPorRol } from '../../utils/roles.js'

/**
 * /login y /registro: en cuanto hay sesión, redirige automáticamente.
 * Si el usuario venía de una ruta protegida, vuelve a ella; si no, va al inicio de su rol.
 */
export default function PublicOnlyRoute() {
  const { autenticado, usuario } = useAuth()
  const location = useLocation()

  if (autenticado) {
    const origen = location.state?.from
    const destino = origen ? `${origen.pathname}${origen.search ?? ''}` : rutaInicioPorRol(usuario.rol)
    return <Navigate to={destino} replace />
  }
  return <Outlet />
}
