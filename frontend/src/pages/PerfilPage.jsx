import { useEffect } from 'react'
import { Link } from 'react-router-dom'
import { Building2, CalendarDays, LayoutDashboard, Mail, ShieldCheck } from 'lucide-react'
import { useAuth } from '../context/AuthContext.jsx'
import { catalogoApi } from '../api/services.js'
import useConsulta from '../hooks/useConsulta.js'
import { ROLES } from '../utils/roles.js'
import { formatFecha, iniciales } from '../utils/format.js'
import { RolBadge } from '../components/ui/Badges.jsx'
import MisAportes from '../components/perfil/MisAportes.jsx'
import PostulacionAsesor from '../components/perfil/PostulacionAsesor.jsx'
import PerfilTutoria from '../components/perfil/PerfilTutoria.jsx'

export default function PerfilPage() {
  const { usuario, refrescarUsuario, tieneRol } = useAuth()
  const { datos: universidades } = useConsulta(() => catalogoApi.universidades(), [], { inicial: [] })

  // El rol puede haber cambiado (p. ej. el Admin Jefe aprobó la postulación): se consulta el actual.
  useEffect(() => {
    refrescarUsuario().catch(() => {})
  }, [refrescarUsuario])

  const universidad = (universidades ?? []).find((u) => u.id === usuario.universidadId)

  return (
    <section className="contenedor space-y-6 py-10">
      <div className="card flex flex-col gap-6 p-6 sm:flex-row sm:items-center">
        <span className="flex h-20 w-20 shrink-0 items-center justify-center rounded-2xl bg-gradient-to-br from-brand-500 to-violet-500 text-2xl font-bold text-white">
          {iniciales(usuario.nombre)}
        </span>
        <div className="min-w-0 flex-1">
          <div className="flex flex-wrap items-center gap-2">
            <h1 className="text-2xl font-bold text-slate-900">{usuario.nombre}</h1>
            <RolBadge rol={usuario.rol} />
          </div>
          <dl className="mt-2 grid gap-1 text-sm text-slate-600 sm:grid-cols-2 lg:grid-cols-3">
            <div className="flex items-center gap-2">
              <dt className="sr-only">Correo</dt>
              <Mail className="h-4 w-4 text-slate-400" aria-hidden="true" />
              <dd className="truncate">{usuario.email}</dd>
            </div>
            <div className="flex items-center gap-2">
              <dt className="sr-only">Universidad</dt>
              <Building2 className="h-4 w-4 text-slate-400" aria-hidden="true" />
              <dd>{universidad?.nombre ?? 'Universidad no especificada'}</dd>
            </div>
            <div className="flex items-center gap-2">
              <dt className="sr-only">Miembro desde</dt>
              <CalendarDays className="h-4 w-4 text-slate-400" aria-hidden="true" />
              <dd>Miembro desde {formatFecha(usuario.creadoEn)}</dd>
            </div>
          </dl>
        </div>
      </div>

      {tieneRol(ROLES.SUB_ADMIN) && (
        <div className="grid gap-4 sm:grid-cols-2">
          <Link to="/moderacion" className="card flex items-center gap-4 p-5 hover:border-brand-300">
            <ShieldCheck className="h-8 w-8 text-violet-600" aria-hidden="true" />
            <span>
              <span className="block font-semibold text-slate-900">Panel de moderación</span>
              <span className="text-sm text-slate-500">Revisa los aportes pendientes.</span>
            </span>
          </Link>
          {tieneRol(ROLES.ADMIN_JEFE) && (
            <Link to="/admin" className="card flex items-center gap-4 p-5 hover:border-brand-300">
              <LayoutDashboard className="h-8 w-8 text-rose-600" aria-hidden="true" />
              <span>
                <span className="block font-semibold text-slate-900">Administración general</span>
                <span className="text-sm text-slate-500">Asesores, Sub-Admins y catálogo.</span>
              </span>
            </Link>
          )}
        </div>
      )}

      {usuario.rol === ROLES.ESTUDIANTE && <PostulacionAsesor />}
      {usuario.rol === ROLES.ASESOR && <PerfilTutoria />}

      <MisAportes />
    </section>
  )
}
