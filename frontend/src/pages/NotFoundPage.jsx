import { Link } from 'react-router-dom'
import { Compass } from 'lucide-react'

export default function NotFoundPage() {
  return (
    <section className="contenedor py-24 text-center">
      <Compass className="mx-auto h-14 w-14 text-brand-500" aria-hidden="true" />
      <h1 className="mt-4 text-3xl font-bold text-slate-900">Página no encontrada</h1>
      <p className="mt-2 text-slate-500">La dirección que buscas no existe o fue movida.</p>
      <div className="mt-8 flex justify-center gap-3">
        <Link to="/" className="btn-primary">
          Ir al inicio
        </Link>
        <Link to="/asignaturas" className="btn-secondary">
          Ver asignaturas
        </Link>
      </div>
    </section>
  )
}
