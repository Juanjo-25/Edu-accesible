import { useState } from 'react'
import { BookOpen, Building2, Layers } from 'lucide-react'
import { adminApi, catalogoApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import { useToast } from '../../context/ToastContext.jsx'
import { erroresDeCampos, mensajeError } from '../../utils/format.js'

/**
 * Hook mínimo para formularios de creación con errores por campo del backend.
 * alTerminar puede devolver los valores con los que debe quedar el formulario (por defecto, vacío).
 */
function useFormulario(inicial, enviarAlBackend, alTerminar) {
  const [valores, setValores] = useState(inicial)
  const [errores, setErrores] = useState({})
  const [enviando, setEnviando] = useState(false)
  const toast = useToast()

  const cambiar = (campo) => (e) => {
    const valor = e.target.type === 'checkbox' ? e.target.checked : e.target.value
    setValores((actual) => ({ ...actual, [campo]: valor }))
  }

  const enviar = async (evento) => {
    evento.preventDefault()
    setErrores({})
    setEnviando(true)
    try {
      const creado = await enviarAlBackend(valores)
      const siguientes = alTerminar?.(creado, valores)
      setValores(siguientes ?? inicial)
      return creado
    } catch (e) {
      setErrores(erroresDeCampos(e))
      toast.error(mensajeError(e))
      return null
    } finally {
      setEnviando(false)
    }
  }

  return { valores, setValores, errores, enviando, cambiar, enviar }
}

function Campo({ id, etiqueta, error, children }) {
  return (
    <div>
      <label htmlFor={id} className="label">
        {etiqueta}
      </label>
      {children}
      {error && <p className="error-campo">{error}</p>}
    </div>
  )
}

function Tarjeta({ icono: Icono, titulo, descripcion, children }) {
  return (
    <section className="card p-6">
      <div className="mb-4 flex items-center gap-3">
        <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-50 text-brand-600">
          <Icono className="h-5 w-5" aria-hidden="true" />
        </span>
        <div>
          <h3 className="font-bold text-slate-900">{titulo}</h3>
          <p className="text-xs text-slate-500">{descripcion}</p>
        </div>
      </div>
      {children}
    </section>
  )
}

export default function GestionCatalogo() {
  const toast = useToast()
  const { datos: universidades, recargar: recargarUniversidades } = useConsulta(() => catalogoApi.universidades(), [], {
    inicial: [],
  })

  // --- Universidad ---
  const universidad = useFormulario(
    { nombre: '', sigla: '', ciudad: '', pais: 'Colombia', destacada: false },
    (v) =>
      adminApi.crearUniversidad({
        nombre: v.nombre.trim(),
        sigla: v.sigla.trim(),
        ciudad: v.ciudad.trim(),
        pais: v.pais.trim() || null,
        destacada: v.destacada,
      }),
    (creada) => {
      toast.exito(`Universidad ${creada.sigla} creada.`)
      recargarUniversidades()
    },
  )

  // --- Facultad ---
  const facultad = useFormulario(
    { universidadId: '', nombre: '' },
    (v) => adminApi.crearFacultad({ universidadId: v.universidadId ? Number(v.universidadId) : null, nombre: v.nombre.trim() }),
    (creada) => {
      toast.exito(`Facultad “${creada.nombre}” creada.`)
      if (String(creada.universidadId) === materia.valores.universidadId) recargarFacultadesMateria()
    },
  )

  // --- Materia (selección en cascada universidad -> facultad) ---
  const materiaInicial = { universidadId: '', facultadId: '', codigo: '', nombre: '', descripcion: '', semestre: '' }
  const materia = useFormulario(
    materiaInicial,
    (v) =>
      adminApi.crearMateria({
        facultadId: v.facultadId ? Number(v.facultadId) : null,
        codigo: v.codigo.trim(),
        nombre: v.nombre.trim(),
        descripcion: v.descripcion.trim() || null,
        semestre: v.semestre ? Number(v.semestre) : null,
      }),
    (creada, valores) => {
      toast.exito(`Materia ${creada.codigo} · ${creada.nombre} creada.`)
      // Conserva la universidad y facultad elegidas para crear varias materias seguidas.
      return { ...materiaInicial, universidadId: valores.universidadId, facultadId: valores.facultadId }
    },
  )

  const { datos: facultadesMateria, recargar: recargarFacultadesMateria } = useConsulta(
    () => catalogoApi.facultades(materia.valores.universidadId),
    [materia.valores.universidadId],
    { habilitada: Boolean(materia.valores.universidadId), inicial: [] },
  )

  const opcionesUniversidad = (
    <>
      <option value="">Selecciona una universidad</option>
      {(universidades ?? []).map((u) => (
        <option key={u.id} value={u.id}>
          {u.sigla} · {u.nombre}
        </option>
      ))}
    </>
  )

  return (
    <div className="grid gap-6 lg:grid-cols-2">
      <Tarjeta icono={Building2} titulo="Nueva universidad" descripcion="Aparecerá en el catálogo y en el registro.">
        <form onSubmit={universidad.enviar} className="space-y-3" noValidate>
          <Campo id="u-nombre" etiqueta="Nombre" error={universidad.errores.nombre}>
            <input id="u-nombre" className="input" value={universidad.valores.nombre} onChange={universidad.cambiar('nombre')} required />
          </Campo>
          <div className="grid grid-cols-2 gap-3">
            <Campo id="u-sigla" etiqueta="Sigla" error={universidad.errores.sigla}>
              <input id="u-sigla" className="input uppercase" value={universidad.valores.sigla} onChange={universidad.cambiar('sigla')} required />
            </Campo>
            <Campo id="u-ciudad" etiqueta="Ciudad" error={universidad.errores.ciudad}>
              <input id="u-ciudad" className="input" value={universidad.valores.ciudad} onChange={universidad.cambiar('ciudad')} required />
            </Campo>
          </div>
          <Campo id="u-pais" etiqueta="País" error={universidad.errores.pais}>
            <input id="u-pais" className="input" value={universidad.valores.pais} onChange={universidad.cambiar('pais')} />
          </Campo>
          <label className="flex items-center gap-2 text-sm text-slate-700">
            <input
              type="checkbox"
              className="h-4 w-4 accent-brand-600"
              checked={universidad.valores.destacada}
              onChange={universidad.cambiar('destacada')}
            />
            Destacar en la página de inicio
          </label>
          <button type="submit" className="btn-primary w-full" disabled={universidad.enviando}>
            {universidad.enviando ? 'Creando...' : 'Crear universidad'}
          </button>
        </form>
      </Tarjeta>

      <Tarjeta icono={Layers} titulo="Nueva facultad / carrera" descripcion="Agrupa las materias dentro de una universidad.">
        <form onSubmit={facultad.enviar} className="space-y-3" noValidate>
          <Campo id="f-universidad" etiqueta="Universidad" error={facultad.errores.universidadId}>
            <select id="f-universidad" className="input" value={facultad.valores.universidadId} onChange={facultad.cambiar('universidadId')}>
              {opcionesUniversidad}
            </select>
          </Campo>
          <Campo id="f-nombre" etiqueta="Nombre de la facultad o carrera" error={facultad.errores.nombre}>
            <input
              id="f-nombre"
              className="input"
              placeholder="Ej: Ingeniería Electrónica"
              value={facultad.valores.nombre}
              onChange={facultad.cambiar('nombre')}
            />
          </Campo>
          <button type="submit" className="btn-primary w-full" disabled={facultad.enviando}>
            {facultad.enviando ? 'Creando...' : 'Crear facultad'}
          </button>
        </form>
      </Tarjeta>

      <div className="lg:col-span-2">
        <Tarjeta icono={BookOpen} titulo="Nueva materia" descripcion="Elige universidad y facultad; el código debe ser único dentro de la facultad.">
          <form onSubmit={materia.enviar} className="grid gap-3 md:grid-cols-2" noValidate>
            <Campo id="m-universidad" etiqueta="Universidad">
              <select
                id="m-universidad"
                className="input"
                value={materia.valores.universidadId}
                onChange={(e) => materia.setValores((actual) => ({ ...actual, universidadId: e.target.value, facultadId: '' }))}
              >
                {opcionesUniversidad}
              </select>
            </Campo>
            <Campo id="m-facultad" etiqueta="Facultad / Carrera" error={materia.errores.facultadId}>
              <select
                id="m-facultad"
                className="input"
                value={materia.valores.facultadId}
                disabled={!materia.valores.universidadId}
                onChange={materia.cambiar('facultadId')}
              >
                <option value="">{materia.valores.universidadId ? 'Selecciona una carrera' : 'Primero elige universidad'}</option>
                {(facultadesMateria ?? []).map((f) => (
                  <option key={f.id} value={f.id}>
                    {f.nombre}
                  </option>
                ))}
              </select>
            </Campo>
            <Campo id="m-codigo" etiqueta="Código" error={materia.errores.codigo}>
              <input id="m-codigo" className="input uppercase" placeholder="ING01179" value={materia.valores.codigo} onChange={materia.cambiar('codigo')} />
            </Campo>
            <Campo id="m-nombre" etiqueta="Nombre" error={materia.errores.nombre}>
              <input id="m-nombre" className="input" placeholder="Cálculo Integral" value={materia.valores.nombre} onChange={materia.cambiar('nombre')} />
            </Campo>
            <Campo id="m-semestre" etiqueta="Semestre (opcional)" error={materia.errores.semestre}>
              <input
                id="m-semestre"
                type="number"
                min="1"
                max="12"
                className="input"
                value={materia.valores.semestre}
                onChange={materia.cambiar('semestre')}
              />
            </Campo>
            <Campo id="m-descripcion" etiqueta="Descripción (opcional)" error={materia.errores.descripcion}>
              <input id="m-descripcion" className="input" value={materia.valores.descripcion} onChange={materia.cambiar('descripcion')} />
            </Campo>
            <div className="md:col-span-2">
              <button type="submit" className="btn-primary w-full md:w-auto" disabled={materia.enviando}>
                {materia.enviando ? 'Creando...' : 'Crear materia'}
              </button>
            </div>
          </form>
        </Tarjeta>
      </div>
    </div>
  )
}
