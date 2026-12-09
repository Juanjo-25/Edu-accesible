export const TIPOS_MATERIAL = [
  { valor: 'TALLERES', etiqueta: 'Talleres' },
  { valor: 'PARCIALES', etiqueta: 'Parciales' },
  { valor: 'EXAMENES', etiqueta: 'Exámenes' },
  { valor: 'LIBROS', etiqueta: 'Libros' },
  { valor: 'FORMULAS', etiqueta: 'Fórmulas' },
]

export const ETIQUETA_TIPO = Object.fromEntries(TIPOS_MATERIAL.map((t) => [t.valor, t.etiqueta]))

export const DIFICULTADES = [
  { valor: 'FACIL', etiqueta: 'Fácil', descripcion: 'Definiciones y conceptos' },
  { valor: 'MEDIA', etiqueta: 'Media', descripcion: 'Comprensión y aplicación' },
  { valor: 'DIFICIL', etiqueta: 'Difícil', descripcion: 'Análisis y ejercicios' },
]

export const CANTIDADES_QUIZ = [5, 10, 15]

export const MONEDAS = ['COP', 'USD']

export const TIPOS_CONTACTO = [
  {
    valor: 'WHATSAPP',
    etiqueta: 'WhatsApp',
    placeholder: '573001234567',
    ayuda: 'Número con indicativo de país, sin espacios ni "+". Ej: 573001234567',
  },
  {
    valor: 'EMAIL',
    etiqueta: 'Correo electrónico',
    placeholder: 'tucorreo@universidad.edu.co',
    ayuda: 'Los estudiantes te escribirán a este correo.',
  },
  {
    valor: 'CALENDARIO',
    etiqueta: 'Enlace de calendario',
    placeholder: 'https://calendly.com/tu-usuario',
    ayuda: 'Calendly, Google Calendar u otro enlace público (https://).',
  },
]

/** Límite del backend (25 MB). */
export const TAMANO_MAXIMO_BYTES = 25 * 1024 * 1024

export const MIN_DESCRIPCION_ASESOR = 30

/** Hoja de vida de los asesores: solo PDF, máximo 5 MB (mismo límite que el backend). */
export const CV_TAMANO_MAXIMO_BYTES = 5 * 1024 * 1024

export const ETIQUETA_ESTRELLAS = { 1: 'Malo', 2: 'Regular', 3: 'Bueno', 4: 'Muy bueno', 5: 'Excelente' }
