import { useEffect, useState } from 'react'
import Modal from './Modal.jsx'

/** Confirma un rechazo pidiendo un motivo opcional (moderación de materiales y postulaciones). */
export default function MotivoModal({ abierto, titulo, descripcion, onCerrar, onConfirmar, enviando }) {
  const [motivo, setMotivo] = useState('')

  useEffect(() => {
    if (abierto) setMotivo('')
  }, [abierto])

  return (
    <Modal abierto={abierto} titulo={titulo} descripcion={descripcion} onCerrar={enviando ? () => {} : onCerrar}>
      <form
        onSubmit={(e) => {
          e.preventDefault()
          onConfirmar(motivo.trim())
        }}
        className="space-y-4"
      >
        <div>
          <label htmlFor="motivo-rechazo" className="label">
            Motivo <span className="font-normal text-slate-400">(opcional, lo verá el usuario)</span>
          </label>
          <textarea
            id="motivo-rechazo"
            rows={3}
            maxLength={500}
            value={motivo}
            onChange={(e) => setMotivo(e.target.value)}
            className="input"
            placeholder="Ej: El archivo está duplicado o no corresponde a la materia."
          />
          <p className="ayuda">{motivo.length}/500</p>
        </div>
        <div className="flex justify-end gap-2">
          <button type="button" className="btn-secondary" onClick={onCerrar} disabled={enviando}>
            Cancelar
          </button>
          <button type="submit" className="btn-danger" disabled={enviando}>
            {enviando ? 'Rechazando...' : 'Confirmar rechazo'}
          </button>
        </div>
      </form>
    </Modal>
  )
}
