import { useSearchParams } from 'react-router-dom'
import { ClipboardList, LayoutDashboard, Library, Users } from 'lucide-react'
import Tabs, { PanelTab } from '../components/ui/Tabs.jsx'
import SolicitudesAsesor from '../components/admin/SolicitudesAsesor.jsx'
import GestionUsuarios from '../components/admin/GestionUsuarios.jsx'
import GestionCatalogo from '../components/admin/GestionCatalogo.jsx'

const SECCIONES = ['solicitudes', 'usuarios', 'catalogo']

export default function AdminPage() {
  const [params, setParams] = useSearchParams()
  const seccion = SECCIONES.includes(params.get('tab')) ? params.get('tab') : 'solicitudes'

  return (
    <section className="contenedor py-10">
      <header className="flex items-start gap-4">
        <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-rose-100 text-rose-700">
          <LayoutDashboard className="h-6 w-6" aria-hidden="true" />
        </span>
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Administración general</h1>
          <p className="mt-1 text-slate-500">
            Aprueba asesores, asigna o revoca Sub-Admins y gestiona universidades, facultades y materias.
          </p>
        </div>
      </header>

      <div className="mt-8">
        <Tabs
          etiqueta="Secciones de administración"
          activa={seccion}
          onCambiar={(nueva) => setParams(nueva === 'solicitudes' ? {} : { tab: nueva }, { replace: true })}
          tabs={[
            { id: 'solicitudes', etiqueta: 'Postulaciones de asesores', icono: ClipboardList },
            { id: 'usuarios', etiqueta: 'Usuarios y Sub-Admins', icono: Users },
            { id: 'catalogo', etiqueta: 'Catálogo académico', icono: Library },
          ]}
        />
        <PanelTab id={seccion}>
          {seccion === 'solicitudes' && <SolicitudesAsesor />}
          {seccion === 'usuarios' && <GestionUsuarios />}
          {seccion === 'catalogo' && <GestionCatalogo />}
        </PanelTab>
      </div>
    </section>
  )
}
