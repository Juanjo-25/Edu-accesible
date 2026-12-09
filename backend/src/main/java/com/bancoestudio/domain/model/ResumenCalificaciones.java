package com.bancoestudio.domain.model;

import java.util.Collection;

/**
 * Promedio (redondeado a un decimal) y cantidad de reseñas de un asesor. Sin reseñas, el promedio es null.
 */
public record ResumenCalificaciones(long total, Double promedio) {

    public static final ResumenCalificaciones VACIO = new ResumenCalificaciones(0, null);

    public ResumenCalificaciones {
        if (total <= 0) {
            total = 0;
            promedio = null;
        } else if (promedio != null) {
            promedio = Math.round(promedio * 10) / 10.0;
        }
    }

    public static ResumenCalificaciones de(Collection<Integer> puntuaciones) {
        if (puntuaciones == null || puntuaciones.isEmpty()) {
            return VACIO;
        }
        double promedio = puntuaciones.stream().mapToInt(Integer::intValue).average().orElse(0);
        return new ResumenCalificaciones(puntuaciones.size(), promedio);
    }
}
