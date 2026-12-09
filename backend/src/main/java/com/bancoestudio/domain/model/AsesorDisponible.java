package com.bancoestudio.domain.model;

import java.util.List;

/**
 * Vista de lectura de un asesor con su nombre, las materias que dicta y el resumen de sus reseñas.
 */
public record AsesorDisponible(
        PerfilAsesor perfil,
        String nombre,
        List<Materia> materias,
        ResumenCalificaciones calificaciones
) {
}
