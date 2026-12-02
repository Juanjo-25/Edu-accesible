import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { LogIn } from 'lucide-react'
import { useAuth } from '../context/AuthContext.jsx'
import { useToast } from '../context/ToastContext.jsx'
import Alerta from '../components/ui/Alerta.jsx'
import { mensajeError } from '../utils/format.js'

export default function LoginPage() {
  const { login } = useAuth()
  const toast = useToast()
  const location = useLocation()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)

  const actualizar = (campo) => (e) => setForm((actual) => ({ ...actual, [campo]: e.target.value }))

  const enviar = async (evento) => {
    evento.preventDefault()
    setError('')
    if (!form.email.trim() || !form.password) {
      setError('Ingresa tu correo y tu contraseña.')
      return
    }
    setEnviando(true)
    try {
      const usuario = await login(form.email.trim(), form.password)
      toast.exito(`¡Hola de nuevo, ${usuario.nombre.split(' ')[0]}!`)
      // La redirección según rol (o a la página de origen) la hace PublicOnlyRoute.
    } catch (e) {
      setError(mensajeError(e))
      setEnviando(false)
    }
  }

  return (
    <section className="contenedor flex justify-center py-16">
      <div className="card w-full max-w-md p-8">
        <span className="flex h-12 w-12 items-center justify-center rounded-xl bg-brand-50 text-brand-600">
          <LogIn className="h-6 w-6" aria-hidden="true" />
        </span>
        <h1 className="mt-4 text-2xl font-bold text-slate-900">Iniciar sesión</h1>
        <p className="mt-1 text-sm text-slate-500">Accede para descargar materiales, generar quizzes y postularte.</p>

        {location.state?.from && (
          <Alerta tipo="info" className="mt-5">
            Inicia sesión para continuar con lo que estabas haciendo.
          </Alerta>
        )}
        {error && (
          <Alerta tipo="error" className="mt-5">
            {error}
          </Alerta>
        )}

        <form onSubmit={enviar} className="mt-6 space-y-4" noValidate>
          <div>
            <label htmlFor="email" className="label">
              Correo electrónico
            </label>
            <input
              id="email"
              type="email"
              autoComplete="email"
              value={form.email}
              onChange={actualizar('email')}
              className="input"
              placeholder="tucorreo@universidad.edu.co"
              required
            />
          </div>
          <div>
            <label htmlFor="password" className="label">
              Contraseña
            </label>
            <input
              id="password"
              type="password"
              autoComplete="current-password"
              value={form.password}
              onChange={actualizar('password')}
              className="input"
              required
            />
          </div>
          <button type="submit" className="btn-primary w-full py-2.5" disabled={enviando}>
            {enviando ? 'Ingresando...' : 'Ingresar'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-500">
          ¿No tienes cuenta?{' '}
          <Link to="/registro" state={location.state} className="font-semibold text-brand-600 hover:text-brand-700">
            Regístrate gratis
          </Link>
        </p>
      </div>
    </section>
  )
}
