package com.bancoestudio.domain.model;

/**
 * Vista de lectura para el catálogo: materia con su facultad y universidad.
 */
public record MateriaResumen(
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
