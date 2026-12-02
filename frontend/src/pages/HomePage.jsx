import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
  ArrowRight,
  BadgeCheck,
  BookOpen,
  BrainCircuit,
  Building2,
  FileUp,
  Library,
  Search,
  ShieldCheck,
  Users,
} from 'lucide-react'
import { catalogoApi, estadisticasApi } from '../api/services.js'
import useConsulta from '../hooks/useConsulta.js'
import { useAuth } from '../context/AuthContext.jsx'
import { formatNumero } from '../utils/format.js'

const PASOS = [
  {
    icono: FileUp,
    titulo: '1. Comparte tus aportes',
    texto: 'Sube talleres, parciales, exámenes, libros u hojas de fórmulas de tus materias.',
  },
  {
    icono: ShieldCheck,
    titulo: '2. Moderación humana',
    texto: 'Un moderador revisa cada aporte. Solo el contenido APROBADO se publica.',
  },
  {
    icono: BrainCircuit,
    titulo: '3. Quiz con IA',
    texto: 'El Agente de IA lee los materiales aprobados y genera cuestionarios para practicar.',
  },
  {
    icono: Users,
    titulo: '4. Asesores reales',
    texto: 'Si necesitas más ayuda, contacta a un tutor verificado con su tarifa por hora.',
  },
]

function Metrica({ icono: Icono, valor, etiqueta, cargando }) {
  return (
    <div className="card flex items-center gap-4 p-5">
      <span className="flex h-12 w-12 items-center justify-center rounded-xl bg-brand-50 text-brand-600">
        <Icono className="h-6 w-6" aria-hidden="true" />
      </span>
      <div>
        <p className="text-2xl font-extrabold text-slate-900">
          {cargando ? <span className="inline-block h-7 w-12 animate-pulse rounded bg-slate-200" /> : formatNumero(valor)}
        </p>
        <p className="text-sm text-slate-500">{etiqueta}</p>
      </div>
    </div>
  )
}

export default function HomePage() {
  const navigate = useNavigate()
  const { autenticado } = useAuth()
  const [busqueda, setBusqueda] = useState('')
  const { datos: estadisticas, cargando: cargandoEstadisticas } = useConsulta(() => estadisticasApi.obtener())
  const { datos: universidades, cargando: cargandoUniversidades } = useConsulta(() => catalogoApi.universidades(), [], {
    inicial: [],
  })

  const destacadas = (universidades ?? []).filter((u) => u.destacada)
  const listaUniversidades = destacadas.length ? destacadas : (universidades ?? []).slice(0, 6)

  const buscar = (evento) => {
    evento.preventDefault()
    const texto = busqueda.trim()
    navigate(texto ? `/asignaturas?q=${encodeURIComponent(texto)}` : '/asignaturas')
  }

  return (
    <>
      {/* Hero con buscador global */}
      <section className="relative overflow-hidden bg-gradient-to-br from-brand-700 via-brand-600 to-violet-600 text-white">
        <div className="absolute -right-24 -top-24 h-80 w-80 rounded-full bg-white/10 blur-3xl" aria-hidden="true" />
        <div className="contenedor relative py-16 sm:py-24">
          <p className="inline-flex items-center gap-2 rounded-full bg-white/15 px-3 py-1 text-xs font-semibold uppercase tracking-wide">
            <BadgeCheck className="h-4 w-4" aria-hidden="true" />
            Contenido verificado por moderadores
          </p>
          <h1 className="mt-5 max-w-3xl text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">
            Estudia con el material de tu universidad, practica con IA y aprende con asesores reales.
          </h1>
          <p className="mt-4 max-w-2xl text-lg text-brand-100">
            Talleres, parciales y exámenes organizados por universidad y materia, quizzes generados a partir de
            ellos y tutores con tarifa transparente.
          </p>

          <form onSubmit={buscar} className="mt-8 flex max-w-2xl flex-col gap-3 sm:flex-row" role="search">
            <label htmlFor="busqueda-global" className="sr-only">
              Buscar materia por nombre o código
            </label>
            <div className="relative flex-1">
              <Search className="pointer-events-none absolute left-4 top-3.5 h-5 w-5 text-slate-400" aria-hidden="true" />
              <input
                id="busqueda-global"
                type="search"
                value={busqueda}
                onChange={(e) => setBusqueda(e.target.value)}
                placeholder="Busca una materia: Cálculo, Bases de Datos, CBS00379..."
                className="w-full rounded-xl border-0 py-3 pl-12 pr-4 text-base text-slate-800 shadow-lg placeholder:text-slate-400 focus:ring-4 focus:ring-white/40"
              />
            </div>
            <button type="submit" className="btn rounded-xl bg-acento-400 px-6 py-3 text-base text-slate-900 hover:bg-acento-300">
              Buscar
              <ArrowRight className="h-5 w-5" aria-hidden="true" />
            </button>
          </form>
        </div>
      </section>

      {/* Métricas en tiempo real */}
      <section className="contenedor -mt-8 relative" aria-label="Métricas de la plataforma">
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <Metrica icono={Library} valor={estadisticas?.totalMateriales} etiqueta="Materiales aprobados" cargando={cargandoEstadisticas} />
          <Metrica icono={BookOpen} valor={estadisticas?.totalMaterias} etiqueta="Materias" cargando={cargandoEstadisticas} />
          <Metrica icono={Users} valor={estadisticas?.totalAsesores} etiqueta="Asesores verificados" cargando={cargandoEstadisticas} />
          <Metrica icono={Building2} valor={estadisticas?.totalUniversidades} etiqueta="Universidades" cargando={cargandoEstadisticas} />
        </div>
      </section>

      {/* Universidades destacadas */}
      <section className="contenedor py-16">
        <div className="flex items-end justify-between gap-4">
          <div>
            <h2 className="text-2xl font-bold text-slate-900">Universidades destacadas</h2>
            <p className="mt-1 text-slate-500">Entra directo al catálogo de tu universidad.</p>
          </div>
          <Link to="/asignaturas" className="hidden text-sm font-semibold text-brand-600 hover:text-brand-700 sm:inline-flex sm:items-center sm:gap-1">
            Ver todo el catálogo <ArrowRight className="h-4 w-4" aria-hidden="true" />
          </Link>
        </div>
        <div className="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {cargandoUniversidades &&
            [1, 2, 3].map((n) => <div key={n} className="card h-24 animate-pulse bg-slate-100" />)}
          {!cargandoUniversidades &&
            listaUniversidades.map((u) => (
              <Link
                key={u.id}
                to={`/asignaturas?universidadId=${u.id}`}
                className="card group flex min-w-0 items-center gap-4 p-5 transition hover:-translate-y-0.5 hover:border-brand-300"
              >
                <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-slate-900 text-xs font-bold text-white">
                  {u.sigla.slice(0, 5)}
                </span>
                <span className="min-w-0 flex-1">
                  <span className="block truncate font-semibold text-slate-900 group-hover:text-brand-700">{u.nombre}</span>
                  <span className="text-sm text-slate-500">
                    {u.ciudad}, {u.pais}
                  </span>
                </span>
                <ArrowRight className="h-5 w-5 text-slate-300 group-hover:text-brand-600" aria-hidden="true" />
              </Link>
            ))}
        </div>
      </section>

      {/* Explicación visual del flujo con IA y asesorías */}
      <section className="border-y border-slate-200 bg-white py-16">
        <div className="contenedor">
          <h2 className="text-center text-2xl font-bold text-slate-900">¿Cómo funciona?</h2>
          <p className="mx-auto mt-2 max-w-2xl text-center text-slate-500">
            Un ciclo colaborativo: la comunidad aporta, los moderadores garantizan la calidad y la IA convierte el
            material en práctica.
          </p>
          <ol className="mt-10 grid gap-6 md:grid-cols-4">
            {PASOS.map(({ icono: Icono, titulo, texto }) => (
              <li key={titulo} className="relative rounded-2xl bg-slate-50 p-6">
                <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-brand-600 text-white">
                  <Icono className="h-5 w-5" aria-hidden="true" />
                </span>
                <h3 className="mt-4 font-semibold text-slate-900">{titulo}</h3>
                <p className="mt-1 text-sm text-slate-600">{texto}</p>
              </li>
            ))}
          </ol>
        </div>
      </section>

      {/* Llamado a la acción */}
      <section className="contenedor py-16">
        <div className="card flex flex-col items-center justify-between gap-6 bg-slate-900 p-8 text-white sm:flex-row sm:p-10">
          <div>
            <h2 className="text-2xl font-bold">¿Dominas una materia?</h2>
            <p className="mt-1 text-slate-300">
              Postúlate como asesor, define tu tarifa por hora y recibe estudiantes directamente por WhatsApp,
              correo o calendario.
            </p>
          </div>
          <Link to={autenticado ? '/perfil' : '/registro'} className="btn shrink-0 bg-white px-6 py-3 text-slate-900 hover:bg-slate-100">
            {autenticado ? 'Postularme ahora' : 'Crear mi cuenta'}
            <ArrowRight className="h-4 w-4" aria-hidden="true" />
          </Link>
        </div>
      </section>
    </>
  )
}
