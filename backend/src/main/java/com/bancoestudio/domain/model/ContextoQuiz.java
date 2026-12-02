package com.bancoestudio.domain.model;

/**
 * Entrada para el generador de cuestionarios: el texto de los materiales aprobados y los parámetros.
 */
public record ContextoQuiz(
        String materiaNombre,
        String textoMateriales,
        int cantidadPreguntas,
        Dificultad dificultad
) {
}
