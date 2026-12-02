import { Link } from 'react-router-dom'
import { GraduationCap } from 'lucide-react'

export default function Footer() {
  return (
    <footer className="border-t border-slate-200 bg-white">
      <div className="contenedor flex flex-col items-center justify-between gap-4 py-8 text-sm text-slate-500 sm:flex-row">
        <div className="flex items-center gap-2">
          <GraduationCap className="h-5 w-5 text-brand-600" aria-hidden="true" />
          <span>
            <strong className="text-slate-700">Banco de Estudio Universitario</strong> · Aprende con material
            verificado
          </span>
        </div>
        <nav aria-label="Enlaces del pie de página" className="flex flex-wrap justify-center gap-x-4 gap-y-2 whitespace-nowrap">
          <Link to="/asignaturas" className="hover:text-slate-800">
            Asignaturas
          </Link>
          <Link to="/registro" className="hover:text-slate-800">
            Crear cuenta
          </Link>
          <Link to="/perfil" className="hover:text-slate-800">
            Postúlate como asesor
          </Link>
        </nav>
      </div>
    </footer>
  )
}
