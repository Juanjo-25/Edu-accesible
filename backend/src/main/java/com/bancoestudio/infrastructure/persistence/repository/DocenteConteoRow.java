package com.bancoestudio.infrastructure.persistence.repository;

/**
 * Proyección JPQL: docente con la cantidad de materiales aprobados en una materia.
 */
public record DocenteConteoRow(
        Long id,
        String nombre,
        Long totalMateriales
) {
}
