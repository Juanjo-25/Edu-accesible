export const ROLES = Object.freeze({
  ESTUDIANTE: 'ROLE_ESTUDIANTE',
  ASESOR: 'ROLE_ASESOR',
  SUB_ADMIN: 'ROLE_SUB_ADMIN',
  ADMIN_JEFE: 'ROLE_ADMIN_JEFE',
})

/**
 * Misma jerarquía que el backend (SecurityConfig):
 * ADMIN_JEFE > SUB_ADMIN > ESTUDIANTE  y  ASESOR > ESTUDIANTE.
 */
const ROLES_EFECTIVOS = {
  [ROLES.ADMIN_JEFE]: [ROLES.ADMIN_JEFE, ROLES.SUB_ADMIN, ROLES.ESTUDIANTE],
  [ROLES.SUB_ADMIN]: [ROLES.SUB_ADMIN, ROLES.ESTUDIANTE],
  [ROLES.ASESOR]: [ROLES.ASESOR, ROLES.ESTUDIANTE],
  [ROLES.ESTUDIANTE]: [ROLES.ESTUDIANTE],
}

export function tieneRol(rolUsuario, ...requeridos) {
  const efectivos = ROLES_EFECTIVOS[rolUsuario] ?? []
  return requeridos.some((rol) => efectivos.includes(rol))
}

export const ETIQUETA_ROL = {
  [ROLES.ESTUDIANTE]: 'Estudiante',
  [ROLES.ASESOR]: 'Asesor',
  [ROLES.SUB_ADMIN]: 'Sub-Admin',
  [ROLES.ADMIN_JEFE]: 'Admin Jefe',
}

export const ESTILO_ROL = {
  [ROLES.ESTUDIANTE]: 'bg-sky-100 text-sky-700',
  [ROLES.ASESOR]: 'bg-emerald-100 text-emerald-700',
  [ROLES.SUB_ADMIN]: 'bg-violet-100 text-violet-700',
  [ROLES.ADMIN_JEFE]: 'bg-rose-100 text-rose-700',
}

/** Redirección automática después de iniciar sesión. */
export function rutaInicioPorRol(rol) {
  switch (rol) {
    case ROLES.ADMIN_JEFE:
      return '/admin'
    case ROLES.SUB_ADMIN:
      return '/moderacion'
    case ROLES.ASESOR:
      return '/perfil'
    default:
      return '/asignaturas'
  }
}
