import { Link, Navigate, Outlet, useLocation } from 'react-router-dom'
import { ShieldAlert } from 'lucide-react'
import { useAuth } from '../../context/AuthContext.jsx'
import PantallaCarga from '../ui/PantallaCarga.jsx'
import { rutaInicioPorRol } from '../../utils/roles.js'

/**
 * Protege rutas por autenticación y, opcionalmente, por rol (respetando la jerarquía).
 * Ej: <ProtectedRoute roles={[ROLES.SUB_ADMIN]} /> admite SUB_ADMIN y ADMIN_JEFE.
 */
export default function ProtectedRoute({ roles }) {
  const { autenticado, verificando, usuario, tieneRol } = useAuth()
  const location = useLocation()

  if (verificando) {
    return <PantallaCarga texto="Verificando tu sesión..." />
  }

  if (!autenticado) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }

  if (roles?.length && !tieneRol(...roles)) {
    return (
      <section className="contenedor py-20">
        <div className="card mx-auto max-w-lg p-8 text-center">
          <ShieldAlert className="mx-auto h-12 w-12 text-rose-500" aria-hidden="true" />
          <h1 className="mt-4 text-2xl font-bold text-slate-900">Acceso restringido</h1>
          <p className="mt-2 text-slate-600">
            Tu rol actual no tiene permisos para ver esta sección. Si crees que es un error, contacta al
            Administrador Jefe.
          </p>
          <Link to={rutaInicioPorRol(usuario.rol)} className="btn-primary mt-6">
            Ir a mi inicio
          </Link>
        </div>
      </section>
    )
  }

  return <Outlet />
}
