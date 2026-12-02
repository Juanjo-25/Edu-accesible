package com.bancoestudio.domain.model;

/**
 * Vista de lectura de un material con los nombres de su autor, su materia y su docente.
 */
public record MaterialDetalle(
        Material material,
        String autorNombre,
        String materiaNombre,
        String materiaCodigo,
        String docenteNombre
) {
}
