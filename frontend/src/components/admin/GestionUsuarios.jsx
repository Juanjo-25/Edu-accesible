import { useState } from 'react'
import { Search, ShieldMinus, ShieldPlus, Users } from 'lucide-react'
import { adminApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import useDebounce from '../../hooks/useDebounce.js'
import { useAuth } from '../../context/AuthContext.jsx'
import { useToast } from '../../context/ToastContext.jsx'
import { ETIQUETA_ROL, ROLES } from '../../utils/roles.js'
import { formatFecha, mensajeError } from '../../utils/format.js'
import { RolBadge } from '../ui/Badges.jsx'
import Alerta from '../ui/Alerta.jsx'
import EstadoVacio from '../ui/EstadoVacio.jsx'
import Spinner from '../ui/Spinner.jsx'

export default function GestionUsuarios() {
  const toast = useToast()
  const { usuario: yo } = useAuth()
  const [texto, setTexto] = useState('')
  const [rol, setRol] = useState('')
  const q = useDebounce(texto.trim(), 350)
  const { datos: usuarios, cargando, error, recargar, setDatos } = useConsulta(() => adminApi.usuarios({ q, rol }), [q, rol], {
    inicial: [],
  })
  const [procesandoId, setProcesandoId] = useState(null)

  const ejecutar = async (usuario, accion) => {
    const promover = accion === 'promover'
    const confirmado = window.confirm(
      promover
        ? `¿Promover a ${usuario.nombre} a Sub-Admin? Podrá aprobar y rechazar materiales.`
        : `¿Revocar los permisos de Sub-Admin de ${usuario.nombre}?`,
    )
    if (!confirmado) return
    setProcesandoId(usuario.id)
    try {
      const actualizado = promover ? await adminApi.promoverSubAdmin(usuario.id) : await adminApi.revocarSubAdmin(usuario.id)
      setDatos((actuales) => actuales.map((u) => (u.id === actualizado.id ? actualizado : u)))
      toast.exito(`${actualizado.nombre} ahora es ${ETIQUETA_ROL[actualizado.rol]}.`)
    } catch (e) {
      toast.error(mensajeError(e))
    } finally {
      setProcesandoId(null)
    }
  }

  return (
    <div>
      <div className="grid gap-3 sm:grid-cols-3">
        <div className="sm:col-span-2">
          <label htmlFor="buscar-usuario" className="label">
            Buscar usuario
          </label>
          <div className="relative">
            <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" aria-hidden="true" />
            <input
              id="buscar-usuario"
              type="search"
              className="input pl-9"
              placeholder="Nombre o correo"
              value={texto}
              onChange={(e) => setTexto(e.target.value)}
            />
          </div>
        </div>
        <div>
          <label htmlFor="filtro-rol" className="label">
            Rol
          </label>
          <select id="filtro-rol" className="input" value={rol} onChange={(e) => setRol(e.target.value)}>
            <option value="">Todos los roles</option>
            {Object.values(ROLES).map((r) => (
              <option key={r} value={r}>
                {ETIQUETA_ROL[r]}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="mt-5">
        {cargando && <Spinner texto="Buscando usuarios..." />}
        {!cargando && error && (
          <Alerta
            tipo="error"
            accion={
              <button type="button" className="btn-secondary btn-sm" onClick={recargar}>
                Reintentar
              </button>
            }
          >
            {error}
          </Alerta>
        )}
        {!cargando && !error && usuarios.length === 0 && <EstadoVacio icono={Users} titulo="No se encontraron usuarios" />}
        {!cargando && !error && usuarios.length > 0 && (
          <div className="card overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-sm">
              <caption className="sr-only">Usuarios de la plataforma</caption>
              <thead className="bg-slate-50 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">
                <tr>
                  <th scope="col" className="px-4 py-3">
                    Usuario
                  </th>
                  <th scope="col" className="px-4 py-3">
                    Rol
                  </th>
                  <th scope="col" className="hidden px-4 py-3 md:table-cell">
                    Registro
                  </th>
                  <th scope="col" className="px-4 py-3 text-right">
                    Acciones
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {usuarios.map((u) => {
                  const esYo = u.id === yo.id
                  const puedePromover = !esYo && (u.rol === ROLES.ESTUDIANTE || u.rol === ROLES.ASESOR)
                  const puedeRevocar = !esYo && u.rol === ROLES.SUB_ADMIN
                  return (
                    <tr key={u.id}>
                      <td className="px-4 py-3">
                        <p className="font-semibold text-slate-900">
                          {u.nombre} {esYo && <span className="text-xs font-normal text-slate-400">(tú)</span>}
                        </p>
                        <p className="text-slate-500">{u.email}</p>
                      </td>
                      <td className="px-4 py-3">
                        <RolBadge rol={u.rol} />
                      </td>
                      <td className="hidden px-4 py-3 text-slate-500 md:table-cell">{formatFecha(u.creadoEn)}</td>
                      <td className="px-4 py-3 text-right">
                        {puedePromover && (
                          <button
                            type="button"
                            className="btn-secondary btn-sm"
                            onClick={() => ejecutar(u, 'promover')}
                            disabled={procesandoId === u.id}
                          >
                            <ShieldPlus className="h-3.5 w-3.5" aria-hidden="true" />
                            Hacer Sub-Admin
                          </button>
                        )}
                        {puedeRevocar && (
                          <button
                            type="button"
                            className="btn btn-sm border border-rose-200 bg-white text-rose-700 hover:bg-rose-50"
                            onClick={() => ejecutar(u, 'revocar')}
                            disabled={procesandoId === u.id}
                          >
                            <ShieldMinus className="h-3.5 w-3.5" aria-hidden="true" />
                            Revocar Sub-Admin
                          </button>
                        )}
                        {!puedePromover && !puedeRevocar && <span className="text-xs text-slate-400">—</span>}
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}
        {!cargando && usuarios.length === 50 && (
          <p className="mt-3 text-xs text-slate-500">Se muestran los primeros 50 resultados. Refina la búsqueda.</p>
        )}
      </div>
    </div>
  )
}
