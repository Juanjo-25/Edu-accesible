import { useEffect, useState } from 'react'
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom'
import { BookOpen, GraduationCap, House, LayoutDashboard, LogOut, Menu, ShieldCheck, UserRound, X } from 'lucide-react'
import { useAuth } from '../../context/AuthContext.jsx'
import { ROLES } from '../../utils/roles.js'
import { RolBadge } from '../ui/Badges.jsx'

/** Menú dinámico: cada rol ve solo las secciones a las que tiene acceso. */
function enlacesPara(autenticado, tieneRol) {
  const enlaces = [
    { to: '/', etiqueta: 'Inicio', icono: House, exacto: true },
    { to: '/asignaturas', etiqueta: 'Asignaturas', icono: BookOpen },
  ]
  if (autenticado) enlaces.push({ to: '/perfil', etiqueta: 'Mi perfil', icono: UserRound })
  if (tieneRol(ROLES.SUB_ADMIN)) enlaces.push({ to: '/moderacion', etiqueta: 'Moderación', icono: ShieldCheck })
  if (tieneRol(ROLES.ADMIN_JEFE)) enlaces.push({ to: '/admin', etiqueta: 'Admin', icono: LayoutDashboard })
  return enlaces
}

const claseEnlace = ({ isActive }) =>
  `inline-flex items-center gap-2 whitespace-nowrap rounded-lg px-3 py-2 text-sm font-semibold transition ${
    isActive ? 'bg-brand-50 text-brand-700' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
  }`

export default function Navbar() {
  const { autenticado, usuario, logout, tieneRol } = useAuth()
  const [menuAbierto, setMenuAbierto] = useState(false)
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const enlaces = enlacesPara(autenticado, tieneRol)

  useEffect(() => setMenuAbierto(false), [pathname])

  const cerrarSesion = () => {
    logout()
    navigate('/')
  }

  return (
    <header className="sticky top-0 z-40 border-b border-slate-200 bg-white/90 backdrop-blur">
      <nav className="contenedor flex h-16 items-center justify-between gap-4" aria-label="Navegación principal">
        <Link to="/" className="flex items-center gap-2 text-slate-900">
          <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-600 text-white">
            <GraduationCap className="h-5 w-5" aria-hidden="true" />
          </span>
          <span className="text-lg font-extrabold tracking-tight">
            Banco<span className="text-brand-600">Estudio</span>
          </span>
        </Link>

        <ul className="hidden items-center gap-1 lg:flex">
          {enlaces.map(({ to, etiqueta, icono: Icono, exacto }) => (
            <li key={to}>
              <NavLink to={to} end={exacto} className={claseEnlace}>
                <Icono className="h-4 w-4" aria-hidden="true" />
                {etiqueta}
              </NavLink>
            </li>
          ))}
        </ul>

        <div className="hidden items-center gap-3 lg:flex">
          {autenticado ? (
            <>
              <div className="text-right leading-tight">
                <p className="max-w-[12rem] truncate text-sm font-semibold text-slate-800">{usuario.nombre}</p>
                <RolBadge rol={usuario.rol} />
              </div>
              <button type="button" onClick={cerrarSesion} className="btn-ghost" title="Cerrar sesión">
                <LogOut className="h-4 w-4" aria-hidden="true" />
                <span className="sr-only xl:not-sr-only">Salir</span>
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn-ghost">
                Iniciar sesión
              </Link>
              <Link to="/registro" className="btn-primary">
                Crear cuenta
              </Link>
            </>
          )}
        </div>

        <button
          type="button"
          className="btn-ghost p-2 lg:hidden"
          onClick={() => setMenuAbierto((abierto) => !abierto)}
          aria-expanded={menuAbierto}
          aria-controls="menu-movil"
        >
          {menuAbierto ? <X className="h-6 w-6" aria-hidden="true" /> : <Menu className="h-6 w-6" aria-hidden="true" />}
          <span className="sr-only">{menuAbierto ? 'Cerrar menú' : 'Abrir menú'}</span>
        </button>
      </nav>

      {menuAbierto && (
        <div id="menu-movil" className="border-t border-slate-200 bg-white lg:hidden">
          <ul className="contenedor flex flex-col gap-1 py-3">
            {enlaces.map(({ to, etiqueta, icono: Icono, exacto }) => (
              <li key={to}>
                <NavLink to={to} end={exacto} className={claseEnlace}>
                  <Icono className="h-4 w-4" aria-hidden="true" />
                  {etiqueta}
                </NavLink>
              </li>
            ))}
          </ul>
          <div className="contenedor border-t border-slate-100 py-3">
            {autenticado ? (
              <div className="flex items-center justify-between gap-3">
                <div>
                  <p className="text-sm font-semibold text-slate-800">{usuario.nombre}</p>
                  <RolBadge rol={usuario.rol} />
                </div>
                <button type="button" onClick={cerrarSesion} className="btn-secondary">
                  <LogOut className="h-4 w-4" aria-hidden="true" />
                  Salir
                </button>
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-2">
                <Link to="/login" className="btn-secondary">
                  Iniciar sesión
                </Link>
                <Link to="/registro" className="btn-primary">
                  Crear cuenta
                </Link>
              </div>
            )}
          </div>
        </div>
      )}
    </header>
  )
}
