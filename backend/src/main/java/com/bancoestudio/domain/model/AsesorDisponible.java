package com.bancoestudio.domain.model;

import java.util.List;

/**
 * Vista de lectura de un asesor con su nombre y las materias que dicta.
 */
public record AsesorDisponible(
        PerfilAsesor perfil,
        String nombre,
        List<Materia> materias
) {
}
