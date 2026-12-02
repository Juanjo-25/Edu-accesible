package com.bancoestudio.domain.model;

import com.bancoestudio.domain.exception.ReglaNegocioException;

import java.time.Instant;
import java.util.List;

/**
 * Cuestionario generado por el Agente de IA a partir de los materiales APROBADOS de una materia.
 */
public record Quiz(
        Long materiaId,
        String materiaNombre,
        Dificultad dificultad,
        String proveedor,
        List<PreguntaQuiz> preguntas,
        List<Long> materialesFuente,
        Instant generadoEn
) {

    public static final int MIN_PREGUNTAS = 3;
    public static final int MAX_PREGUNTAS = 15;

    public static void validarCantidad(int cantidad) {
        if (cantidad < MIN_PREGUNTAS || cantidad > MAX_PREGUNTAS) {
            throw new ReglaNegocioException("La cantidad de preguntas debe estar entre "
                    + MIN_PREGUNTAS + " y " + MAX_PREGUNTAS);
        }
    }
}
