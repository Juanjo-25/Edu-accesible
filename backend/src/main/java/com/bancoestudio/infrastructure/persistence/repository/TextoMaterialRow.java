package com.bancoestudio.infrastructure.persistence.repository;

/**
 * Proyección JPQL: texto extraído de un material aprobado.
 */
public record TextoMaterialRow(
        Long materialId,
        String titulo,
        String contenido
) {
}
