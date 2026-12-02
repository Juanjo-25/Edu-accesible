import { Link, useParams, useSearchParams } from 'react-router-dom'
import { BrainCircuit, Building2, ChevronLeft, FileText, Layers, Users } from 'lucide-react'
import { catalogoApi } from '../api/services.js'
import useConsulta from '../hooks/useConsulta.js'
import PantallaCarga from '../components/ui/PantallaCarga.jsx'
import Alerta from '../components/ui/Alerta.jsx'
import Tabs, { PanelTab } from '../components/ui/Tabs.jsx'
import MaterialesTab from '../components/materia/MaterialesTab.jsx'
import QuizTab from '../components/materia/QuizTab.jsx'
import AsesoresTab from '../components/materia/AsesoresTab.jsx'

const PESTANAS = ['materiales', 'quiz', 'asesores']

export default function AsignaturaDetallePage() {
  const { id } = useParams()
  const [params, setParams] = useSearchParams()
  const pestana = PESTANAS.includes(params.get('tab')) ? params.get('tab') : 'materiales'
  const { datos: materia, cargando, error, recargar } = useConsulta(() => catalogoApi.materia(id), [id])

  if (cargando) return <PantallaCarga texto="Cargando materia..." />

  if (error || !materia) {
    return (
      <section className="contenedor py-16">
        <Alerta tipo="error" titulo="No pudimos cargar la materia">
          {error}
        </Alerta>
        <div className="mt-6 flex gap-3">
          <button type="button" className="btn-secondary" onClick={recargar}>
            Reintentar
          </button>
          <Link to="/asignaturas" className="btn-primary">
            Volver al catálogo
          </Link>
        </div>
      </section>
    )
  }

  // Cada pestaña tiene su propia URL: /asignaturas/5?tab=quiz
  const cambiarPestana = (nueva) => setParams(nueva === 'materiales' ? {} : { tab: nueva }, { replace: true })

  return (
    <>
      <section className="border-b border-slate-200 bg-white">
        <div className="contenedor py-8">
          <Link
            to={`/asignaturas?universidadId=${materia.universidad.id}`}
            className="inline-flex items-center gap-1 text-sm font-semibold text-slate-500 hover:text-brand-700"
          >
            <ChevronLeft className="h-4 w-4" aria-hidden="true" />
            Catálogo de {materia.universidad.sigla}
          </Link>
          <div className="mt-4 flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
            <div>
              <div className="flex flex-wrap items-center gap-2">
                <span className="badge bg-brand-50 text-brand-700 ring-1 ring-inset ring-brand-200">{materia.codigo}</span>
                {materia.semestre && <span className="badge bg-slate-100 text-slate-600">Semestre {materia.semestre}</span>}
              </div>
              <h1 className="mt-3 text-3xl font-extrabold tracking-tight text-slate-900 sm:text-4xl">{materia.nombre}</h1>
              <p className="mt-2 flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-slate-500">
                <span className="inline-flex items-center gap-1">
                  <Building2 className="h-4 w-4" aria-hidden="true" />
                  {materia.universidad.nombre}
                </span>
                <span className="inline-flex items-center gap-1">
                  <Layers className="h-4 w-4" aria-hidden="true" />
                  {materia.facultad.nombre}
                </span>
              </p>
              {materia.descripcion && <p className="mt-3 max-w-3xl text-slate-600">{materia.descripcion}</p>}
            </div>
            <dl className="grid shrink-0 grid-cols-2 gap-3">
              <div className="rounded-xl bg-slate-50 px-5 py-3 text-center">
                <dt className="text-xs font-medium text-slate-500">Materiales</dt>
                <dd className="text-2xl font-bold text-slate-900">{materia.totalMaterialesAprobados}</dd>
              </div>
              <div className="rounded-xl bg-slate-50 px-5 py-3 text-center">
                <dt className="text-xs font-medium text-slate-500">Asesores</dt>
                <dd className="text-2xl font-bold text-slate-900">{materia.totalAsesores}</dd>
              </div>
            </dl>
          </div>
        </div>
      </section>

      <section className="contenedor py-6">
        <Tabs
          etiqueta={`Secciones de ${materia.nombre}`}
          activa={pestana}
          onCambiar={cambiarPestana}
          tabs={[
            { id: 'materiales', etiqueta: 'Materiales', icono: FileText, contador: materia.totalMaterialesAprobados },
            { id: 'quiz', etiqueta: 'Generador de Quiz IA', icono: BrainCircuit },
            { id: 'asesores', etiqueta: 'Asesores disponibles', icono: Users, contador: materia.totalAsesores },
          ]}
        />
        <PanelTab id={pestana}>
          {pestana === 'materiales' && <MaterialesTab materia={materia} />}
          {pestana === 'quiz' && <QuizTab materia={materia} />}
          {pestana === 'asesores' && <AsesoresTab materia={materia} />}
        </PanelTab>
      </section>
    </>
  )
}
