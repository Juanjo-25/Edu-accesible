package com.bancoestudio.infrastructure.persistence.repository;

/**
 * Proyección JPQL (constructor expression) del catálogo de materias.
 */
public record MateriaResumenRow(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Integer semestre,
        Long facultadId,
        String facultadNombre,
        Long universidadId,
        String universidadNombre,
        String universidadSigla
) {
}
