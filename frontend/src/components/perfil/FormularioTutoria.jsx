import { useState } from 'react'
import SelectorMaterias from '../ui/SelectorMaterias.jsx'
import Alerta from '../ui/Alerta.jsx'
import { MIN_DESCRIPCION_ASESOR, MONEDAS, TIPOS_CONTACTO } from '../../utils/constantes.js'
import { erroresDeCampos, mensajeError } from '../../utils/format.js'

const VACIO = {
  descripcion: '',
  tarifaHora: '',
  moneda: 'COP',
  tipoContacto: 'WHATSAPP',
  contacto: '',
  materias: [],
  activo: true,
}

function validar(form) {
  const errores = {}
  const descripcion = form.descripcion.trim()
  if (descripcion.length < MIN_DESCRIPCION_ASESOR)
    errores.descripcion = `Describe tu experiencia con al menos ${MIN_DESCRIPCION_ASESOR} caracteres.`
  if (!(Number(form.tarifaHora) > 0)) errores.tarifaHora = 'La tarifa debe ser mayor que cero.'
  const contacto = form.contacto.trim()
  if (!contacto) errores.contacto = 'El medio de contacto es obligatorio.'
  else if (form.tipoContacto === 'WHATSAPP') {
    const digitos = contacto.replace(/\D/g, '')
    if (digitos.length < 10 || digitos.length > 15) errores.contacto = 'Incluye el indicativo del país. Ej: 573001234567'
  } else if (form.tipoContacto === 'EMAIL' && !/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(contacto)) {
    errores.contacto = 'Escribe un correo válido.'
  } else if (form.tipoContacto === 'CALENDARIO' && !/^https?:\/\/\S+\.\S+/.test(contacto)) {
    errores.contacto = 'Escribe una URL que empiece por https://'
  }
  if (form.materias.length === 0) errores.materiaIds = 'Selecciona al menos una materia.'
  return errores
}

/**
 * Formulario compartido: postulación (estudiante) y edición del perfil de tutoría (asesor).
 */
export default function FormularioTutoria({ valoresIniciales, onEnviar, textoBoton, mostrarActivo = false }) {
  const [form, setForm] = useState({ ...VACIO, ...valoresIniciales })
  const [errores, setErrores] = useState({})
  const [errorGeneral, setErrorGeneral] = useState('')
  const [enviando, setEnviando] = useState(false)
  const tipoContacto = TIPOS_CONTACTO.find((t) => t.valor === form.tipoContacto) ?? TIPOS_CONTACTO[0]

  const cambiar = (campo, valor) => setForm((actual) => ({ ...actual, [campo]: valor }))

  const enviar = async (evento) => {
    evento.preventDefault()
    setErrorGeneral('')
    const encontrados = validar(form)
    setErrores(encontrados)
    if (Object.keys(encontrados).length) return
    setEnviando(true)
    try {
      await onEnviar({
        descripcion: form.descripcion.trim(),
        tarifaHora: Number(form.tarifaHora),
        moneda: form.moneda,
        tipoContacto: form.tipoContacto,
        contacto: form.contacto.trim(),
        materiaIds: form.materias.map((m) => m.id),
        activo: form.activo,
      })
    } catch (e) {
      setErrores(erroresDeCampos(e))
      setErrorGeneral(mensajeError(e))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form onSubmit={enviar} className="space-y-5" noValidate>
      {errorGeneral && <Alerta tipo="error">{errorGeneral}</Alerta>}

      <div>
        <label htmlFor="tutoria-descripcion" className="label">
          Experiencia y presentación
        </label>
        <textarea
          id="tutoria-descripcion"
          rows={5}
          maxLength={3000}
          value={form.descripcion}
          onChange={(e) => cambiar('descripcion', e.target.value)}
          className={`input ${errores.descripcion ? 'input-error' : ''}`}
          placeholder="Ej: Estudiante de 8.º semestre de Ingeniería, monitor de Cálculo durante 2 años, promedio 4.5..."
        />
        <div className="flex justify-between">
          {errores.descripcion ? <p className="error-campo">{errores.descripcion}</p> : <span />}
          <p className="ayuda">{form.descripcion.trim().length}/3000</p>
        </div>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <div>
          <label htmlFor="tutoria-tarifa" className="label">
            Tarifa por hora
          </label>
          <input
            id="tutoria-tarifa"
            type="number"
            min="1"
            step={form.moneda === 'USD' ? '0.5' : '1000'}
            inputMode="decimal"
            value={form.tarifaHora}
            onChange={(e) => cambiar('tarifaHora', e.target.value)}
            className={`input ${errores.tarifaHora ? 'input-error' : ''}`}
            placeholder={form.moneda === 'USD' ? '15' : '35000'}
          />
          {errores.tarifaHora && <p className="error-campo">{errores.tarifaHora}</p>}
        </div>
        <div>
          <label htmlFor="tutoria-moneda" className="label">
            Moneda
          </label>
          <select
            id="tutoria-moneda"
            value={form.moneda}
            onChange={(e) => cambiar('moneda', e.target.value)}
            className="input"
          >
            {MONEDAS.map((m) => (
              <option key={m} value={m}>
                {m === 'COP' ? 'COP · Peso colombiano' : 'USD · Dólar estadounidense'}
              </option>
            ))}
          </select>
        </div>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <div>
          <label htmlFor="tutoria-tipo-contacto" className="label">
            Medio de contacto
          </label>
          <select
            id="tutoria-tipo-contacto"
            value={form.tipoContacto}
            onChange={(e) => cambiar('tipoContacto', e.target.value)}
            className="input"
          >
            {TIPOS_CONTACTO.map((t) => (
              <option key={t.valor} value={t.valor}>
                {t.etiqueta}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="tutoria-contacto" className="label">
            {tipoContacto.etiqueta}
          </label>
          <input
            id="tutoria-contacto"
            value={form.contacto}
            onChange={(e) => cambiar('contacto', e.target.value)}
            className={`input ${errores.contacto ? 'input-error' : ''}`}
            placeholder={tipoContacto.placeholder}
          />
          {errores.contacto ? <p className="error-campo">{errores.contacto}</p> : <p className="ayuda">{tipoContacto.ayuda}</p>}
        </div>
      </div>

      <SelectorMaterias
        seleccionadas={form.materias}
        onCambiar={(materias) => cambiar('materias', materias)}
        error={errores.materiaIds}
      />

      {mostrarActivo && (
        <label className="flex items-start gap-3 rounded-xl bg-slate-50 p-4">
          <input
            type="checkbox"
            checked={form.activo}
            onChange={(e) => cambiar('activo', e.target.checked)}
            className="mt-0.5 h-4 w-4 accent-brand-600"
          />
          <span>
            <span className="block text-sm font-semibold text-slate-800">Perfil visible para los estudiantes</span>
            <span className="block text-xs text-slate-500">
              Desactívalo temporalmente si no tienes disponibilidad; tu perfil dejará de aparecer en las materias.
            </span>
          </span>
        </label>
      )}

      <div className="flex justify-end">
        <button type="submit" className="btn-primary" disabled={enviando}>
          {enviando ? 'Guardando...' : textoBoton}
        </button>
      </div>
    </form>
  )
}
