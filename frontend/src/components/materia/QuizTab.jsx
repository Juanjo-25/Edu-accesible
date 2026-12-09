import { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { BrainCircuit, CircleCheck, CircleX, Lightbulb, LoaderCircle, RotateCcw, Sparkles, Trophy } from 'lucide-react'
import { docentesApi, quizApi } from '../../api/services.js'
import useConsulta from '../../hooks/useConsulta.js'
import { useAuth } from '../../context/AuthContext.jsx'
import { CANTIDADES_QUIZ, DIFICULTADES } from '../../utils/constantes.js'
import { mensajeError } from '../../utils/format.js'
import Alerta from '../ui/Alerta.jsx'
import TextoConMatematicas from '../ui/TextoConMatematicas.jsx'

const LETRAS = ['A', 'B', 'C', 'D', 'E', 'F']

function Configurador({ materia, docentes, onGenerar, generando }) {
  const [cantidad, setCantidad] = useState(5)
  const [dificultad, setDificultad] = useState('MEDIA')
  const [docenteId, setDocenteId] = useState('')

  return (
    <form
      onSubmit={(e) => {
        e.preventDefault()
        const elegido = docentes.find((d) => String(d.id) === docenteId)
        onGenerar(cantidad, dificultad, elegido ?? null)
      }}
      className="card p-6"
    >
      <div className="flex items-start gap-4">
        <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-gradient-to-br from-brand-600 to-violet-600 text-white">
          <BrainCircuit className="h-6 w-6" aria-hidden="true" />
        </span>
        <div>
          <h2 className="text-lg font-bold text-slate-900">Genera un quiz con el Agente de IA</h2>
          <p className="text-sm text-slate-500">
            Las preguntas se crean exclusivamente a partir de los materiales APROBADOS de {materia.nombre}.
          </p>
        </div>
      </div>

      {docentes.length > 0 && (
        <div className="mt-6">
          <label htmlFor="quiz-docente" className="label">
            Basado en materiales de
          </label>
          <select
            id="quiz-docente"
            className="input sm:max-w-sm"
            value={docenteId}
            onChange={(e) => setDocenteId(e.target.value)}
          >
            <option value="">Todos los docentes</option>
            {docentes.map((d) => (
              <option key={d.id} value={d.id}>
                {d.nombre} ({d.totalMateriales} {d.totalMateriales === 1 ? 'material' : 'materiales'})
              </option>
            ))}
          </select>
          <p className="ayuda">Elige un docente para practicar con el estilo de sus talleres y parciales.</p>
        </div>
      )}

      <fieldset className="mt-6">
        <legend className="label">Cantidad de preguntas</legend>
        <div className="flex gap-2">
          {CANTIDADES_QUIZ.map((n) => (
            <label
              key={n}
              className={`cursor-pointer rounded-lg px-5 py-2 text-sm font-semibold ring-1 ring-inset transition ${
                cantidad === n ? 'bg-brand-600 text-white ring-brand-600' : 'bg-white text-slate-700 ring-slate-300 hover:bg-slate-50'
              }`}
            >
              <input
                type="radio"
                name="cantidad"
                value={n}
                checked={cantidad === n}
                onChange={() => setCantidad(n)}
                className="sr-only"
              />
              {n}
            </label>
          ))}
        </div>
      </fieldset>

      <fieldset className="mt-5">
        <legend className="label">Dificultad</legend>
        <div className="grid gap-2 sm:grid-cols-3">
          {DIFICULTADES.map((d) => (
            <label
              key={d.valor}
              className={`cursor-pointer rounded-xl p-3 ring-1 ring-inset transition ${
                dificultad === d.valor ? 'bg-brand-50 ring-2 ring-brand-500' : 'bg-white ring-slate-300 hover:bg-slate-50'
              }`}
            >
              <input
                type="radio"
                name="dificultad"
                value={d.valor}
                checked={dificultad === d.valor}
                onChange={() => setDificultad(d.valor)}
                className="sr-only"
              />
              <span className="block text-sm font-semibold text-slate-900">{d.etiqueta}</span>
              <span className="block text-xs text-slate-500">{d.descripcion}</span>
            </label>
          ))}
        </div>
      </fieldset>

      {materia.totalMaterialesAprobados === 0 && (
        <Alerta tipo="aviso" className="mt-5">
          Esta materia aún no tiene materiales aprobados. Sube un PDF en la pestaña Materiales; cuando un moderador
          lo apruebe, podrás generar quizzes.
        </Alerta>
      )}

      <button type="submit" className="btn-primary mt-6 w-full py-3 sm:w-auto" disabled={generando}>
        {generando ? (
          <LoaderCircle className="h-4 w-4 animate-spin" aria-hidden="true" />
        ) : (
          <Sparkles className="h-4 w-4" aria-hidden="true" />
        )}
        {generando ? 'El Agente de IA está leyendo los materiales...' : 'Generar quiz'}
      </button>
    </form>
  )
}

function Pregunta({ pregunta, seleccion, onSeleccionar, calificado }) {
  const acerto = seleccion === pregunta.indiceCorrecto
  return (
    <fieldset className="card p-5">
      <legend className="sr-only">Pregunta {pregunta.numero}</legend>
      <div className="flex items-start gap-3">
        <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-slate-900 text-sm font-bold text-white">
          {pregunta.numero}
        </span>
        <TextoConMatematicas as="p" className="pt-1 font-semibold text-slate-900" texto={pregunta.enunciado} />
      </div>
      <div className="mt-4 grid gap-2">
        {pregunta.opciones.map((opcion, indice) => {
          const elegida = seleccion === indice
          const esCorrecta = indice === pregunta.indiceCorrecto
          let estilo = 'ring-slate-200 hover:bg-slate-50'
          if (!calificado && elegida) estilo = 'bg-brand-50 ring-2 ring-brand-500'
          if (calificado && esCorrecta) estilo = 'bg-emerald-50 ring-2 ring-emerald-500'
          if (calificado && elegida && !esCorrecta) estilo = 'bg-rose-50 ring-2 ring-rose-500'
          return (
            <label
              key={indice}
              className={`flex items-center gap-3 rounded-xl bg-white px-4 py-3 text-sm ring-1 ring-inset transition ${estilo} ${
                calificado ? 'cursor-default' : 'cursor-pointer'
              }`}
            >
              <input
                type="radio"
                name={`pregunta-${pregunta.numero}`}
                value={indice}
                checked={elegida}
                disabled={calificado}
                onChange={() => onSeleccionar(indice)}
                className="h-4 w-4 accent-brand-600"
              />
              <span className="font-semibold text-slate-400">{LETRAS[indice]}.</span>
              <TextoConMatematicas className="flex-1 text-slate-800" texto={opcion} />
              {calificado && esCorrecta && <CircleCheck className="h-5 w-5 text-emerald-600" aria-label="Respuesta correcta" />}
              {calificado && elegida && !esCorrecta && <CircleX className="h-5 w-5 text-rose-600" aria-label="Tu respuesta" />}
            </label>
          )
        })}
      </div>
      {calificado && (
        <div
          className={`mt-4 flex items-start gap-3 rounded-xl px-4 py-3 text-sm ${
            acerto ? 'bg-emerald-50 text-emerald-800' : 'bg-amber-50 text-amber-900'
          }`}
        >
          <Lightbulb className="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true" />
          <p>
            <strong>{acerto ? '¡Correcto! ' : seleccion === undefined ? 'Sin responder. ' : 'Incorrecto. '}</strong>
            <TextoConMatematicas texto={pregunta.explicacion} />
          </p>
        </div>
      )}
    </fieldset>
  )
}

export default function QuizTab({ materia }) {
  const { autenticado } = useAuth()
  const location = useLocation()
  const [quiz, setQuiz] = useState(null)
  const [respuestas, setRespuestas] = useState({})
  const [calificado, setCalificado] = useState(false)
  const [generando, setGenerando] = useState(false)
  const [error, setError] = useState('')
  const [docenteDelQuiz, setDocenteDelQuiz] = useState(null)
  const { datos: docentesMateria } = useConsulta(() => docentesApi.deMateria(materia.id), [materia.id], {
    habilitada: autenticado,
    inicial: { docentes: [], materialesSinDocente: 0 },
  })

  if (!autenticado) {
    return (
      <div className="card p-8 text-center">
        <BrainCircuit className="mx-auto h-12 w-12 text-brand-500" aria-hidden="true" />
        <h2 className="mt-4 text-lg font-bold text-slate-900">Inicia sesión para practicar con IA</h2>
        <p className="mt-1 text-sm text-slate-500">Genera cuestionarios ilimitados a partir del material aprobado.</p>
        <Link to="/login" state={{ from: location }} className="btn-primary mt-5">
          Iniciar sesión
        </Link>
      </div>
    )
  }

  const generar = async (cantidad, dificultad, docente) => {
    setGenerando(true)
    setError('')
    try {
      const nuevo = await quizApi.generar(materia.id, cantidad, dificultad, docente?.id)
      setDocenteDelQuiz(docente)
      setQuiz(nuevo)
      setRespuestas({})
      setCalificado(false)
    } catch (e) {
      setError(mensajeError(e))
    } finally {
      setGenerando(false)
    }
  }

  const reiniciar = () => {
    setRespuestas({})
    setCalificado(false)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  if (!quiz) {
    return (
      <div className="mx-auto max-w-3xl space-y-4">
        {error && <Alerta tipo="error">{error}</Alerta>}
        <Configurador
          materia={materia}
          docentes={docentesMateria?.docentes ?? []}
          onGenerar={generar}
          generando={generando}
        />
      </div>
    )
  }

  const total = quiz.preguntas.length
  const respondidas = Object.keys(respuestas).length
  const aciertos = quiz.preguntas.filter((p) => respuestas[p.numero] === p.indiceCorrecto).length
  const porcentaje = total ? Math.round((aciertos * 100) / total) : 0
  const dificultad = DIFICULTADES.find((d) => d.valor === quiz.dificultad)?.etiqueta ?? quiz.dificultad

  return (
    <div className="mx-auto max-w-3xl space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-lg font-bold text-slate-900">
            Quiz de {quiz.materiaNombre} · {total} preguntas · {dificultad}
          </h2>
          <p className="text-xs text-slate-500">
            {quiz.proveedor === 'demo'
              ? 'Generado en modo demo (sin modelo de lenguaje).'
              : `Generado con ${quiz.proveedor} a partir de ${quiz.materialesFuente.length} material(es) aprobado(s).`}
            {docenteDelQuiz ? ` Docente: ${docenteDelQuiz.nombre}.` : ' Todos los docentes.'}
          </p>
        </div>
        <button type="button" className="btn-secondary" onClick={() => setQuiz(null)}>
          <Sparkles className="h-4 w-4" aria-hidden="true" />
          Nuevo quiz
        </button>
      </div>

      {calificado && (
        <div className="card flex items-center gap-4 bg-gradient-to-r from-brand-600 to-violet-600 p-6 text-white" role="status">
          <Trophy className="h-10 w-10 shrink-0" aria-hidden="true" />
          <div className="flex-1">
            <p className="text-2xl font-extrabold">
              {aciertos} / {total} correctas ({porcentaje}%)
            </p>
            <p className="text-sm text-brand-100">
              {porcentaje >= 80
                ? '¡Excelente dominio del tema!'
                : porcentaje >= 60
                  ? 'Buen trabajo. Repasa las explicaciones de las que fallaste.'
                  : 'Sigue practicando: revisa los materiales y vuelve a intentarlo.'}
            </p>
          </div>
          <button type="button" className="btn shrink-0 bg-white text-slate-900 hover:bg-slate-100" onClick={reiniciar}>
            <RotateCcw className="h-4 w-4" aria-hidden="true" />
            Reintentar
          </button>
        </div>
      )}

      {quiz.preguntas.map((pregunta) => (
        <Pregunta
          key={pregunta.numero}
          pregunta={pregunta}
          seleccion={respuestas[pregunta.numero]}
          calificado={calificado}
          onSeleccionar={(indice) => setRespuestas((actuales) => ({ ...actuales, [pregunta.numero]: indice }))}
        />
      ))}

      {!calificado && (
        <div className="sticky bottom-4 card flex flex-col items-center justify-between gap-3 p-4 sm:flex-row">
          <p className="text-sm text-slate-600">
            Respondidas <strong>{respondidas}</strong> de {total}
            {respondidas < total && ' · las preguntas sin responder cuentan como incorrectas'}
          </p>
          <button type="button" className="btn-primary w-full sm:w-auto" onClick={() => setCalificado(true)} disabled={respondidas === 0}>
            <CircleCheck className="h-4 w-4" aria-hidden="true" />
            Calificar respuestas
          </button>
        </div>
      )}
    </div>
  )
}
