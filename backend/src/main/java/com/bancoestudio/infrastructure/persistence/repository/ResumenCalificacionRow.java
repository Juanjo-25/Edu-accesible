package com.bancoestudio.infrastructure.persistence.repository;

/**
 * Proyección JPQL: cantidad de reseñas y promedio de estrellas de un asesor.
 */
public record ResumenCalificacionRow(
        Long asesorId,
        Long total,
        Double promedio
) {
}
