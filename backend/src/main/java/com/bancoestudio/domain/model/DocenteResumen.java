package com.bancoestudio.domain.model;

/**
 * Docente con la cantidad de materiales publicados (aprobados) que tiene en una materia.
 */
public record DocenteResumen(
        Long id,
        String nombre,
        long totalMateriales
) {
}
