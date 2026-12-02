import { useEffect, useState } from 'react'
import { FileUp } from 'lucide-react'
import Modal from '../ui/Modal.jsx'
import Alerta from '../ui/Alerta.jsx'
import { materialesApi } from '../../api/services.js'
import { useToast } from '../../context/ToastContext.jsx'
import { TAMANO_MAXIMO_BYTES, TIPOS_MATERIAL } from '../../utils/constantes.js'
import { erroresDeCampos, formatBytes, mensajeError } from '../../utils/format.js'
import CampoDocente from './CampoDocente.jsx'

const FORMULARIO_INICIAL = {
  titulo: '',
  descripcion: '',
  tipo: 'TALLERES',
  archivo: null,
  docente: { id: null, nombre: '' },
}
const TIPOS_IMAGEN = ['image/png', 'image/jpeg', 'image/webp']

function validar(form) {
  const errores = {}
  if (!form.titulo.trim()) errores.titulo = 'Escribe un título descriptivo.'
  else if (form.titulo.trim().length > 200) errores.titulo = 'Máximo 200 caracteres.'
  if (!form.docente.id && form.docente.nombre.trim().length < 3) {
    errores.docente = 'Indica el docente que dictó este material (elígelo de la lista o escribe su nombre).'
  }
  if (form.descripcion.length > 2000) errores.descripcion = 'Máximo 2000 caracteres.'
  if (!form.archivo) {
    errores.archivo = 'Selecciona un archivo.'
  } else {
    const esPdf = form.archivo.type === 'application/pdf'
    const esImagen = TIPOS_IMAGEN.includes(form.archivo.type)
    if (!esPdf && !(esImagen && form.tipo === 'FORMULAS')) {
      errores.archivo =
        form.tipo === 'FORMULAS' ? 'Las fórmulas pueden ser PDF, PNG, JPG o WEBP.' : 'Este tipo de material debe ser un PDF.'
    } else if (form.archivo.size > TAMANO_MAXIMO_BYTES) {
      errores.archivo = `El archivo pesa ${formatBytes(form.archivo.size)}; el máximo es 25 MB.`
    }
  }
  return errores
}

export default function SubirMaterialModal({ abierto, materia, onCerrar }) {
  const toast = useToast()
  const [form, setForm] = useState(FORMULARIO_INICIAL)
  const [errores, setErrores] = useState({})
  const [errorGeneral, setErrorGeneral] = useState('')
  const [progreso, setProgreso] = useState(null)

  useEffect(() => {
    if (abierto) {
      setForm(FORMULARIO_INICIAL)
      setErrores({})
      setErrorGeneral('')
      setProgreso(null)
    }
  }, [abierto])

  const enviando = progreso !== null
  const aceptados = form.tipo === 'FORMULAS' ? 'application/pdf,image/png,image/jpeg,image/webp' : 'application/pdf'

  const enviar = async (evento) => {
    evento.preventDefault()
    setErrorGeneral('')
    const encontrados = validar(form)
    setErrores(encontrados)
    if (Object.keys(encontrados).length) return

    setProgreso(0)
    try {
      await materialesApi.subir(
        materia.id,
        {
          archivo: form.archivo,
          titulo: form.titulo.trim(),
          descripcion: form.descripcion.trim(),
          tipo: form.tipo,
          docenteId: form.docente.id,
          docenteNombre: form.docente.id ? null : form.docente.nombre.trim(),
        },
        setProgreso,
      )
      toast.exito('¡Gracias por tu aporte! Quedó PENDIENTE y lo verás publicado cuando un moderador lo apruebe.')
      onCerrar()
    } catch (e) {
      setErrores(erroresDeCampos(e))
      setErrorGeneral(mensajeError(e))
      setProgreso(null)
    }
  }

  return (
    <Modal
      abierto={abierto}
      onCerrar={enviando ? () => {} : onCerrar}
      titulo="Subir nuevo aporte"
      descripcion={`${materia.codigo} · ${materia.nombre}`}
    >
      {errorGeneral && (
        <Alerta tipo="error" className="mb-4">
          {errorGeneral}
        </Alerta>
      )}
      <form onSubmit={enviar} className="space-y-4" noValidate>
        <div>
          <label htmlFor="material-titulo" className="label">
            Título
          </label>
          <input
            id="material-titulo"
            className={`input ${errores.titulo ? 'input-error' : ''}`}
            value={form.titulo}
            onChange={(e) => setForm({ ...form, titulo: e.target.value })}
            placeholder="Ej: Parcial 1 resuelto 2025-1"
            maxLength={200}
          />
          {errores.titulo && <p className="error-campo">{errores.titulo}</p>}
        </div>

        <div>
          <label htmlFor="material-tipo" className="label">
            Tipo de material
          </label>
          <select
            id="material-tipo"
            className="input"
            value={form.tipo}
            onChange={(e) => setForm({ ...form, tipo: e.target.value })}
          >
            {TIPOS_MATERIAL.map((t) => (
              <option key={t.valor} value={t.valor}>
                {t.etiqueta}
              </option>
            ))}
          </select>
        </div>

        <CampoDocente
          universidadId={materia.universidad.id}
          valor={form.docente}
          onCambiar={(docente) => setForm((actual) => ({ ...actual, docente }))}
          error={errores.docente}
        />

        <div>
          <label htmlFor="material-descripcion" className="label">
            Descripción <span className="font-normal text-slate-400">(opcional)</span>
          </label>
          <textarea
            id="material-descripcion"
            rows={3}
            className={`input ${errores.descripcion ? 'input-error' : ''}`}
            value={form.descripcion}
            onChange={(e) => setForm({ ...form, descripcion: e.target.value })}
            placeholder="Temas que cubre, profesor, semestre..."
            maxLength={2000}
          />
          {errores.descripcion && <p className="error-campo">{errores.descripcion}</p>}
        </div>

        <div>
          <label htmlFor="material-archivo" className="label">
            Archivo
          </label>
          <label
            htmlFor="material-archivo"
            className={`flex cursor-pointer flex-col items-center justify-center rounded-xl border-2 border-dashed px-4 py-6 text-center transition hover:border-brand-400 hover:bg-brand-50/40 ${
              errores.archivo ? 'border-rose-300' : 'border-slate-300'
            }`}
          >
            <FileUp className="h-8 w-8 text-slate-400" aria-hidden="true" />
            {form.archivo ? (
              <span className="mt-2 text-sm font-semibold text-slate-700">
                {form.archivo.name} <span className="font-normal text-slate-500">({formatBytes(form.archivo.size)})</span>
              </span>
            ) : (
              <span className="mt-2 text-sm text-slate-600">
                <strong className="text-brand-600">Elige un archivo</strong> ·{' '}
                {form.tipo === 'FORMULAS' ? 'PDF o imagen' : 'PDF'} hasta 25 MB
              </span>
            )}
          </label>
          <input
            id="material-archivo"
            type="file"
            accept={aceptados}
            className="sr-only"
            onChange={(e) => setForm({ ...form, archivo: e.target.files?.[0] ?? null })}
          />
          {errores.archivo && <p className="error-campo">{errores.archivo}</p>}
          <p className="ayuda">
            Si es un PDF con texto, la plataforma lo extrae automáticamente para que el Agente de IA genere quizzes.
          </p>
        </div>

        {enviando && (
          <div aria-live="polite">
            <div className="h-2 overflow-hidden rounded-full bg-slate-100">
              <div className="h-full bg-brand-600 transition-all" style={{ width: `${progreso}%` }} />
            </div>
            <p className="mt-1 text-xs text-slate-500">
              {progreso < 100 ? `Subiendo... ${progreso}%` : 'Procesando el archivo y extrayendo texto...'}
            </p>
          </div>
        )}

        <div className="flex justify-end gap-2 pt-2">
          <button type="button" className="btn-secondary" onClick={onCerrar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-primary" disabled={enviando}>
            {enviando ? 'Subiendo...' : 'Enviar a moderación'}
          </button>
        </div>
      </form>
    </Modal>
  )
}
