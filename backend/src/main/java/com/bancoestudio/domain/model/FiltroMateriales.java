package com.bancoestudio.domain.model;

/**
 * Filtros opcionales del listado público de materiales de una materia.
 *
 * @param tipo       null = todos los tipos
 * @param docenteId  null = todos los docentes
 * @param sinDocente true = solo los materiales antiguos que no tienen docente asignado
 */
public record FiltroMateriales(
        TipoMaterial tipo,
        Long docenteId,
        boolean sinDocente
) {

    public static FiltroMateriales todos() {
        return new FiltroMateriales(null, null, false);
    }
}
