package com.bancoestudio.domain.model;

/**
 * Vista de lectura para la cabecera de /asignaturas/:id.
 */
public record MateriaDetalle(
        Materia materia,
        Facultad facultad,
        Universidad universidad,
        long totalMaterialesAprobados,
        long totalAsesores
) {
}
