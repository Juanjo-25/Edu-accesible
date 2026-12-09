import api from './client.js'

const datos = (respuesta) => respuesta.data

/** Quita parámetros vacíos para no enviar "?universidadId=&q=". */
function limpiar(params = {}) {
  return Object.fromEntries(
    Object.entries(params).filter(([, valor]) => valor !== undefined && valor !== null && valor !== ''),
  )
}

export const authApi = {
  login: (email, password) => api.post('/auth/login', { email, password }).then(datos),
  registro: (payload) => api.post('/auth/registro', payload).then(datos),
  me: () => api.get('/auth/me').then(datos),
}

export const estadisticasApi = {
  obtener: () => api.get('/estadisticas').then(datos),
}

export const catalogoApi = {
  universidades: () => api.get('/catalogo/universidades').then(datos),
  facultades: (universidadId) => api.get(`/catalogo/universidades/${universidadId}/facultades`).then(datos),
  materias: ({ universidadId, facultadId, q } = {}) =>
    api.get('/catalogo/materias', { params: limpiar({ universidadId, facultadId, q }) }).then(datos),
  materia: (materiaId) => api.get(`/catalogo/materias/${materiaId}`).then(datos),
}

export const materialesApi = {
  /** Filtros opcionales: tipo, docenteId y sinDocente (materiales antiguos sin docente). */
  aprobados: (materiaId, { tipo, docenteId, sinDocente } = {}) =>
    api
      .get(`/materias/${materiaId}/materiales`, {
        params: limpiar({ tipo, docenteId, sinDocente: sinDocente || undefined }),
      })
      .then(datos),
  /** El docente es obligatorio: docenteId (existente) o docenteNombre (nuevo). */
  subir: (materiaId, { archivo, titulo, descripcion, tipo, docenteId, docenteNombre }, onProgreso) => {
    const formulario = new FormData()
    formulario.append('archivo', archivo)
    formulario.append('titulo', titulo)
    formulario.append('tipo', tipo)
    if (descripcion) formulario.append('descripcion', descripcion)
    if (docenteId) formulario.append('docenteId', docenteId)
    else if (docenteNombre) formulario.append('docenteNombre', docenteNombre)
    return api
      .post(`/materias/${materiaId}/materiales`, formulario, {
        onUploadProgress: (evento) => {
          if (onProgreso && evento.total) onProgreso(Math.round((evento.loaded * 100) / evento.total))
        },
      })
      .then(datos)
  },
  misAportes: () => api.get('/materiales/mis-aportes').then(datos),
  /** URL firmada y temporal de Supabase Storage. vista=true para previsualizar en el navegador. */
  urlDescarga: (materialId, vista = false) =>
    api.get(`/materiales/${materialId}/descarga`, { params: { vista } }).then(datos),
}

export const moderacionApi = {
  listar: (estado = 'PENDIENTE') => api.get('/moderacion/materiales', { params: { estado } }).then(datos),
  aprobar: (materialId) => api.patch(`/moderacion/materiales/${materialId}/aprobar`).then(datos),
  rechazar: (materialId, motivo) =>
    api.patch(`/moderacion/materiales/${materialId}/rechazar`, { motivo: motivo || null }).then(datos),
}

export const quizApi = {
  /** docenteId opcional: usa solo los materiales de ese docente. */
  generar: (materiaId, cantidadPreguntas, dificultad, docenteId) =>
    api
      .post(`/materias/${materiaId}/quiz`, { cantidadPreguntas, dificultad, docenteId: docenteId || null })
      .then(datos),
}

export const docentesApi = {
  /** Autocompletado de docentes de una universidad. */
  buscar: (universidadId, q) =>
    api.get(`/catalogo/universidades/${universidadId}/docentes`, { params: limpiar({ q }) }).then(datos),
  /** { docentes: [{ id, nombre, totalMateriales }], materialesSinDocente } de una materia. */
  deMateria: (materiaId) => api.get(`/materias/${materiaId}/docentes`).then(datos),
}

export const asesoresApi = {
  deMateria: (materiaId) => api.get(`/materias/${materiaId}/asesores`).then(datos),
  postularse: (payload) => api.post('/asesores/solicitudes', payload).then(datos),
  /** Devuelve null si el usuario nunca se ha postulado (204 No Content). */
  miSolicitud: () => api.get('/asesores/solicitudes/mia').then((r) => (r.status === 204 ? null : r.data)),
  miPerfil: () => api.get('/asesores/perfil').then(datos),
  actualizarPerfil: (payload) => api.put('/asesores/perfil', payload).then(datos),
  /** ASESOR: publica o reemplaza su hoja de vida (PDF de máximo 5 MB). Devuelve el perfil actualizado. */
  subirCv: (archivo, onProgreso) => {
    const formulario = new FormData()
    formulario.append('archivo', archivo)
    return api
      .post('/asesores/perfil/cv', formulario, {
        onUploadProgress: (evento) => {
          if (onProgreso && evento.total) onProgreso(Math.round((evento.loaded * 100) / evento.total))
        },
      })
      .then(datos)
  },
  eliminarCv: () => api.delete('/asesores/perfil/cv').then(datos),
  /** URL firmada y temporal de la hoja de vida. vista=true para abrirla en el navegador. */
  urlCv: (asesorId, vista = false) => api.get(`/asesores/${asesorId}/cv`, { params: { vista } }).then(datos),
}

export const calificacionesApi = {
  /** Público: { total, promedio, distribucion: { 5: n, ..., 1: n }, calificaciones: [...] } */
  deAsesor: (asesorId) => api.get(`/asesores/${asesorId}/calificaciones`).then(datos),
  /** Devuelve null si el usuario aún no ha calificado a este asesor (204 No Content). */
  mia: (asesorId) =>
    api.get(`/asesores/${asesorId}/calificaciones/mia`).then((r) => (r.status === 204 ? null : r.data)),
  /** Crea o reemplaza la reseña propia. */
  guardar: (asesorId, { puntuacion, comentario }) =>
    api.put(`/asesores/${asesorId}/calificaciones/mia`, { puntuacion, comentario: comentario || null }).then(datos),
  eliminarMia: (asesorId) => api.delete(`/asesores/${asesorId}/calificaciones/mia`),
  /** SUB_ADMIN o ADMIN_JEFE: retira una reseña ofensiva o falsa. */
  eliminarComoModerador: (calificacionId) => api.delete(`/moderacion/calificaciones/${calificacionId}`),
}

export const adminApi = {
  solicitudes: (estado = 'PENDIENTE') => api.get('/admin/solicitudes-asesor', { params: { estado } }).then(datos),
  aprobarSolicitud: (solicitudId) => api.patch(`/admin/solicitudes-asesor/${solicitudId}/aprobar`).then(datos),
  rechazarSolicitud: (solicitudId, motivo) =>
    api.patch(`/admin/solicitudes-asesor/${solicitudId}/rechazar`, { motivo: motivo || null }).then(datos),
  usuarios: ({ q, rol } = {}) => api.get('/admin/usuarios', { params: limpiar({ q, rol }) }).then(datos),
  promoverSubAdmin: (usuarioId) => api.patch(`/admin/usuarios/${usuarioId}/promover-subadmin`).then(datos),
  revocarSubAdmin: (usuarioId) => api.patch(`/admin/usuarios/${usuarioId}/revocar-subadmin`).then(datos),
  crearUniversidad: (payload) => api.post('/admin/universidades', payload).then(datos),
  crearFacultad: (payload) => api.post('/admin/facultades', payload).then(datos),
  crearMateria: (payload) => api.post('/admin/materias', payload).then(datos),
}
