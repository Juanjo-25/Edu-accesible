import { BadgeCheck } from 'lucide-react'
import { asesoresApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import { useToast } from '../../context/ToastContext.jsx'
import Alerta from '../ui/Alerta.jsx'
import Spinner from '../ui/Spinner.jsx'
import FormularioTutoria from './FormularioTutoria.jsx'
import HojaDeVida from './HojaDeVida.jsx'
import { TarjetaAsesor } from '../materia/AsesoresTab.jsx'

/** Panel del ASESOR: edición de tarifa, materias, descripción y contacto, con vista previa de su tarjeta. */
export default function PerfilTutoria() {
  const toast = useToast()
  const { datos: perfil, cargando, error, setDatos, recargar } = useConsulta(() => asesoresApi.miPerfil())

  const guardar = async (payload) => {
    const actualizado = await asesoresApi.actualizarPerfil(payload)
    setDatos(actualizado)
    toast.exito('Perfil de tutoría actualizado.')
  }

  return (
    <section className="card p-6" aria-labelledby="titulo-tutoria">
      <div className="flex items-start gap-4">
        <span className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600">
          <BadgeCheck className="h-6 w-6" aria-hidden="true" />
        </span>
        <div>
          <h2 id="titulo-tutoria" className="titulo-seccion">
            Mi perfil de asesor
          </h2>
          <p className="text-sm text-slate-500">
            Así te ven los estudiantes en la pestaña “Asesores disponibles”, con tu hoja de vida y tus reseñas.
          </p>
        </div>
      </div>

      <div className="mt-5">
        {cargando && <Spinner texto="Cargando tu perfil de tutoría..." />}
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
        {!cargando && !error && perfil && (
          <div className="mb-6">
            {/* El CV tiene su propia fecha: actualizar el perfil aquí no reinicia el formulario de abajo. */}
            <HojaDeVida perfil={perfil} onActualizado={setDatos} />
          </div>
        )}
        {!cargando && !error && perfil && (
          <div className="grid gap-8 lg:grid-cols-5">
            <div className="lg:col-span-3">
              <FormularioTutoria
                key={perfil.actualizadoEn}
                mostrarActivo
                textoBoton="Guardar cambios"
                onEnviar={guardar}
                valoresIniciales={{
                  descripcion: perfil.descripcion,
                  tarifaHora: perfil.tarifaHora,
                  moneda: perfil.moneda,
                  tipoContacto: perfil.tipoContacto,
                  contacto: perfil.contacto,
                  materias: perfil.materias,
                  activo: perfil.activo,
                }}
              />
            </div>
            <div className="lg:col-span-2">
              <p className="label">Vista previa</p>
              {!perfil.activo && (
                <Alerta tipo="aviso" className="mb-3">
                  Tu perfil está oculto para los estudiantes.
                </Alerta>
              )}
              <TarjetaAsesor
                asesor={perfil}
                materia={perfil.materias[0] ? { nombre: perfil.materias[0].nombre, codigo: perfil.materias[0].codigo } : null}
              />
            </div>
          </div>
        )}
      </div>
    </section>
  )
}
