package com.bancoestudio.domain.model;

import java.util.List;

/**
 * Vista de lectura de una postulación con los datos del usuario y las materias seleccionadas.
 */
public record SolicitudAsesorDetalle(
        SolicitudAsesor solicitud,
        String usuarioNombre,
        String usuarioEmail,
        List<Materia> materias
) {
}
