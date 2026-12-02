package com.bancoestudio.domain.model;

/**
 * Vista de lectura de un material con los nombres de su autor y su materia.
 */
public record MaterialDetalle(
        Material material,
        String autorNombre,
        String materiaNombre,
        String materiaCodigo
) {
}
