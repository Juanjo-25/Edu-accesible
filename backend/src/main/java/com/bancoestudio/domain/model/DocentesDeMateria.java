package com.bancoestudio.domain.model;

import java.util.List;

/**
 * Docentes que tienen materiales publicados en una materia, más los materiales antiguos sin docente asignado.
 */
public record DocentesDeMateria(
        List<DocenteResumen> docentes,
        long materialesSinDocente
) {
}
