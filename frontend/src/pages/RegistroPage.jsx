import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { UserPlus } from 'lucide-react'
import { useAuth } from '../context/AuthContext.jsx'
import { useToast } from '../context/ToastContext.jsx'
import { catalogoApi } from '../api/services.js'
import useConsulta from '../hooks/useConsulta.js'
import Alerta from '../components/ui/Alerta.jsx'
import { erroresDeCampos, mensajeError } from '../utils/format.js'

const EMAIL_VALIDO = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/

function validar(form) {
  const errores = {}
  if (!form.nombre.trim()) errores.nombre = 'Escribe tu nombre completo.'
  if (!EMAIL_VALIDO.test(form.email.trim())) errores.email = 'Escribe un correo válido.'
  if (form.password.length < 8) errores.password = 'Mínimo 8 caracteres.'
  else if (!/[A-Za-zÁÉÍÓÚáéíóúÑñ]/.test(form.password) || !/\d/.test(form.password))
    errores.password = 'Debe incluir al menos una letra y un número.'
  if (form.confirmacion !== form.password) errores.confirmacion = 'Las contraseñas no coinciden.'
  return errores
}

export default function RegistroPage() {
  const { registro } = useAuth()
  const toast = useToast()
  const location = useLocation()
  const { datos: universidades } = useConsulta(() => catalogoApi.universidades(), [], { inicial: [] })
  const [form, setForm] = useState({ nombre: '', email: '', password: '', confirmacion: '', universidadId: '' })
  const [errores, setErrores] = useState({})
  const [errorGeneral, setErrorGeneral] = useState('')
  const [enviando, setEnviando] = useState(false)

  const actualizar = (campo) => (e) => setForm((actual) => ({ ...actual, [campo]: e.target.value }))

  const enviar = async (evento) => {
    evento.preventDefault()
    setErrorGeneral('')
    const encontrados = validar(form)
    setErrores(encontrados)
    if (Object.keys(encontrados).length) return

    setEnviando(true)
    try {
      const usuario = await registro({
        nombre: form.nombre.trim(),
        email: form.email.trim(),
        password: form.password,
        universidadId: form.universidadId ? Number(form.universidadId) : null,
      })
      toast.exito(`¡Bienvenido, ${usuario.nombre.split(' ')[0]}! Tu cuenta de estudiante está lista.`)
    } catch (e) {
      setErrores(erroresDeCampos(e))
      setErrorGeneral(mensajeError(e))
      setEnviando(false)
    }
  }

  const campo = (id, etiqueta, props = {}) => (
    <div>
      <label htmlFor={id} className="label">
        {etiqueta}
      </label>
      <input
        id={id}
        value={form[id]}
        onChange={actualizar(id)}
        className={`input ${errores[id] ? 'input-error' : ''}`}
        aria-invalid={Boolean(errores[id])}
        aria-describedby={errores[id] ? `${id}-error` : undefined}
        {...props}
      />
      {errores[id] && (
        <p id={`${id}-error`} className="error-campo">
          {errores[id]}
        </p>
      )}
    </div>
  )

  return (
    <section className="contenedor flex justify-center py-16">
      <div className="card w-full max-w-md p-8">
        <span className="flex h-12 w-12 items-center justify-center rounded-xl bg-brand-50 text-brand-600">
          <UserPlus className="h-6 w-6" aria-hidden="true" />
        </span>
        <h1 className="mt-4 text-2xl font-bold text-slate-900">Crear cuenta</h1>
        <p className="mt-1 text-sm text-slate-500">
          Te registras como <strong>Estudiante</strong>. Luego puedes postularte como asesor desde tu perfil.
        </p>

        {errorGeneral && (
          <Alerta tipo="error" className="mt-5">
            {errorGeneral}
          </Alerta>
        )}

        <form onSubmit={enviar} className="mt-6 space-y-4" noValidate>
          {campo('nombre', 'Nombre completo', { autoComplete: 'name', placeholder: 'Ana María Pérez' })}
          {campo('email', 'Correo electrónico', {
            type: 'email',
            autoComplete: 'email',
            placeholder: 'tucorreo@universidad.edu.co',
          })}
          <div>
            <label htmlFor="universidadId" className="label">
              Universidad <span className="font-normal text-slate-400">(opcional)</span>
            </label>
            <select id="universidadId" value={form.universidadId} onChange={actualizar('universidadId')} className="input">
              <option value="">Selecciona tu universidad</option>
              {(universidades ?? []).map((u) => (
                <option key={u.id} value={u.id}>
                  {u.nombre}
                </option>
              ))}
            </select>
          </div>
          {campo('password', 'Contraseña', { type: 'password', autoComplete: 'new-password' })}
          {campo('confirmacion', 'Confirmar contraseña', { type: 'password', autoComplete: 'new-password' })}
          <p className="ayuda">Mínimo 8 caracteres, con al menos una letra y un número.</p>
          <button type="submit" className="btn-primary w-full py-2.5" disabled={enviando}>
            {enviando ? 'Creando cuenta...' : 'Crear cuenta'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-500">
          ¿Ya tienes cuenta?{' '}
          <Link to="/login" state={location.state} className="font-semibold text-brand-600 hover:text-brand-700">
            Inicia sesión
          </Link>
        </p>
      </div>
    </section>
  )
}
